package org.example;

import org.example.config.AppConfig;
import org.example.exception.DataLoadException;
import org.example.exception.DataValidationException;
import org.example.exception.PcaComputationException;
import org.example.metrics.MethodMetrics;
import org.example.metrics.PerformanceMonitor;
import org.example.model.IrisDataset;
import org.example.model.PcaResult;
import org.example.model.PreprocessedData;
import org.example.service.DataPreprocessor;
import org.example.service.IrisDataLoader;
import org.example.service.LinearAlgebraService;
import org.example.service.PcaService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IrisPcaAopTest {

    private static AnnotationConfigApplicationContext context;
    private static IrisDataLoader loader;
    private static DataPreprocessor preprocessor;
    private static PcaService pcaService;
    private static PerformanceMonitor monitor;

    @BeforeAll
    static void setUp() {
        context = new AnnotationConfigApplicationContext(AppConfig.class);
        loader = context.getBean(IrisDataLoader.class);
        preprocessor = context.getBean(DataPreprocessor.class);
        pcaService = context.getBean(PcaService.class);
        monitor = context.getBean(PerformanceMonitor.class);
    }

    @AfterAll
    static void tearDown() {
        context.close();
    }

    @BeforeEach
    void resetMetrics() {
        monitor.reset();
    }

    @Test
    void servicesAreAopProxies() {
        assertTrue(AopUtils.isAopProxy(pcaService));
        assertTrue(AopUtils.isAopProxy(loader));
    }

    @Test
    void loadsWholeIrisDataset() {
        IrisDataset ds = loader.load(IrisDataLoader.DEFAULT_RESOURCE);
        assertEquals(150, ds.size());
        assertEquals(3, ds.labels().stream().distinct().count());
    }

    @Test
    void standardizationGivesZeroMeanUnitVariance() {
        PreprocessedData data = preprocessor.preprocess(loader.load(IrisDataLoader.DEFAULT_RESOURCE));
        for (int j = 0; j < data.columns(); j++) {
            double mean = 0;
            for (double[] row : data.standardized()) {
                mean += row[j] / data.rows();
            }
            assertEquals(0.0, mean, 1e-9);
        }
    }

    @Test
    void pcaMatchesKnownIrisResults() {
        PcaResult r = pcaService.fit(preprocessor.preprocess(loader.load(IrisDataLoader.DEFAULT_RESOURCE)), 2);

        // Standartlaştırılmış Iris için bilinen değerler: PC1 ~ %73, PC2 ~ %23
        assertEquals(0.73, r.explainedVarianceRatio()[0], 0.01);
        assertEquals(0.23, r.explainedVarianceRatio()[1], 0.01);
        assertEquals(4.0, sum(r.eigenvalues()), 1e-9); // korelasyon matrisinin izi = özellik sayısı
        assertEquals(1.0, r.cumulativeVarianceRatio()[3], 1e-12);
        assertEquals(150, r.projected().length);
        // Geri oluşturma hatası atılan özdeğerlerin toplamı * (n-1)/n / d olmalı
        double expected = (r.eigenvalues()[2] + r.eigenvalues()[3]) * 149.0 / 150.0 / 4.0;
        assertEquals(expected, r.reconstructionError(), 1e-9);
    }

    @Test
    void timingAspectCollectsMetrics() {
        pcaService.fit(preprocessor.preprocess(loader.load(IrisDataLoader.DEFAULT_RESOURCE)), 2);
        assertTrue(monitor.snapshot().stream().map(MethodMetrics::methodName)
                .anyMatch("PcaService.fit"::equals));
        assertTrue(monitor.snapshot().stream().map(MethodMetrics::methodName)
                .anyMatch("LinearAlgebraService.eigenDecomposition"::equals));
        assertTrue(monitor.validationChecks() > 0);
    }

    @Test
    void validationAspectRejectsInvalidComponentCount() {
        PreprocessedData data = preprocessor.preprocess(loader.load(IrisDataLoader.DEFAULT_RESOURCE));
        assertThrows(DataValidationException.class, () -> pcaService.fit(data, 0));
        assertThrows(DataValidationException.class, () -> pcaService.fit(data, 5));
        assertEquals(2, monitor.validationFailures());
    }

    @Test
    void missingFileRaisesDataLoadException() {
        assertThrows(DataLoadException.class, () -> loader.load("yok.csv"));
        assertEquals(1L, monitor.errorCounts().get("DataLoadException"));
    }

    @Test
    void unexpectedRuntimeErrorIsWrapped() {
        LinearAlgebraService la = context.getBean(LinearAlgebraService.class);
        PcaComputationException e = assertThrows(PcaComputationException.class,
                () -> la.project(new double[][]{{1, 2, 3}}, new double[][]{{1}}));
        assertTrue(e.getCause() instanceof ArrayIndexOutOfBoundsException);
    }

    private static double sum(double[] values) {
        double s = 0;
        for (double v : values) {
            s += v;
        }
        return s;
    }
}
