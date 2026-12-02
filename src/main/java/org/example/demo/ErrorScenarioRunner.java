package org.example.demo;

import org.example.exception.AppException;
import org.example.model.IrisDataset;
import org.example.model.IrisSample;
import org.example.model.PreprocessedData;
import org.example.service.DataPreprocessor;
import org.example.service.IrisDataLoader;
import org.example.service.LinearAlgebraService;
import org.example.service.PcaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Hata yakalama ve veri doğrulama mekanizmalarını göstermek için bilinçli olarak
 * hatalı çağrılar yapar. Her senaryoda hatayı AOP katmanı loglar ve sayar;
 * burada yalnızca beklenen hatanın geldiği kontrol edilir.
 */
@Component
public class ErrorScenarioRunner {

    private static final Logger log = LoggerFactory.getLogger(ErrorScenarioRunner.class);

    private final IrisDataLoader loader;
    private final DataPreprocessor preprocessor;
    private final PcaService pcaService;
    private final LinearAlgebraService linearAlgebra;

    public ErrorScenarioRunner(IrisDataLoader loader, DataPreprocessor preprocessor,
                               PcaService pcaService, LinearAlgebraService linearAlgebra) {
        this.loader = loader;
        this.preprocessor = preprocessor;
        this.pcaService = pcaService;
        this.linearAlgebra = linearAlgebra;
    }

    public void runAll(IrisDataset validDataset) {
        log.info("========== HATA YÖNETİMİ VE DOĞRULAMA SENARYOLARI ==========");
        PreprocessedData valid = preprocessor.preprocess(validDataset);

        scenario("1) Var olmayan veri dosyası",
                () -> loader.load("data/olmayan_dosya.csv"));

        scenario("2) Geçersiz bileşen sayısı (k = 7 > 4 özellik)",
                () -> pcaService.fit(valid, 7));

        scenario("3) Negatif ve sonsuz ölçüm içeren veri seti",
                () -> preprocessor.preprocess(corruptedDataset(validDataset)));

        scenario("4) Beklenmeyen çalışma zamanı hatası (boyut uyumsuz matris çarpımı)",
                () -> linearAlgebra.project(valid.standardized(), new double[][]{{1.0, 0.0}}));

        log.info("========== SENARYOLAR TAMAMLANDI ==========");
    }

    private static void scenario(String name, Runnable action) {
        log.info("Senaryo {}", name);
        try {
            action.run();
            log.warn("Senaryo {}: hata bekleniyordu ama oluşmadı!", name);
        } catch (AppException e) {
            log.info("Senaryo sonucu: beklenen hata yakalandı -> {}", e.getClass().getSimpleName());
        }
    }

    private static IrisDataset corruptedDataset(IrisDataset source) {
        List<IrisSample> samples = new ArrayList<>(source.samples());
        samples.set(0, new IrisSample(-5.1, 3.5, 1.4, 0.2, "setosa"));
        samples.set(1, new IrisSample(4.9, Double.POSITIVE_INFINITY, 1.4, 0.2, "setosa"));
        return new IrisDataset(samples, "bozuk-veri (demo)", 0);
    }
}
