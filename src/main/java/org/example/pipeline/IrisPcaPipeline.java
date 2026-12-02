package org.example.pipeline;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.model.DatasetSummary;
import org.example.model.IrisDataset;
import org.example.model.PcaResult;
import org.example.model.PreprocessedData;
import org.example.service.ChartService;
import org.example.service.DataPreprocessor;
import org.example.service.DatasetExplorer;
import org.example.service.IrisDataLoader;
import org.example.service.PcaService;
import org.example.service.ResultExporter;
import org.example.support.ConsoleReportPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

/**
 * Uçtan uca iş akışı: yükle -> incele -> ön işle -> PCA -> görselleştir -> kaydet.
 * <p>
 * Dikkat: Bu sınıfta (ve servislerde) zamanlama, loglama, doğrulama veya hata yakalama
 * kodu yoktur. Bu kesişen ilgiler (cross-cutting concerns) tamamen aspect'ler tarafından
 * eklenir; iş mantığı sade kalır.
 */
@Component
public class IrisPcaPipeline {

    private static final Logger log = LoggerFactory.getLogger(IrisPcaPipeline.class);

    private final IrisDataLoader loader;
    private final DatasetExplorer explorer;
    private final DataPreprocessor preprocessor;
    private final PcaService pcaService;
    private final ChartService chartService;
    private final ResultExporter exporter;
    private final ConsoleReportPrinter printer;

    public IrisPcaPipeline(IrisDataLoader loader, DatasetExplorer explorer, DataPreprocessor preprocessor,
                           PcaService pcaService, ChartService chartService, ResultExporter exporter,
                           ConsoleReportPrinter printer) {
        this.loader = loader;
        this.explorer = explorer;
        this.preprocessor = preprocessor;
        this.pcaService = pcaService;
        this.chartService = chartService;
        this.exporter = exporter;
        this.printer = printer;
    }

    @LogStep("Iris PCA iş akışı")
    @Timed(warnThresholdMs = 10_000)
    public AnalysisOutcome run(String source, int nComponents, Path outputDir) {
        IrisDataset dataset = loader.load(source);

        DatasetSummary summary = explorer.describe(dataset);
        printer.printDatasetSummary(summary);

        PreprocessedData data = preprocessor.preprocess(dataset);

        PcaResult result = pcaService.fit(data, nComponents);
        printer.printPcaResult(result);

        List<Path> charts = chartService.createPcaCharts(result, outputDir);
        List<Path> files = exporter.export(result, outputDir);
        List<Path> all = java.util.stream.Stream.concat(charts.stream(), files.stream()).toList();
        log.info("Oluşturulan dosyalar: {}", all);
        return new AnalysisOutcome(summary, result, all);
    }
}
