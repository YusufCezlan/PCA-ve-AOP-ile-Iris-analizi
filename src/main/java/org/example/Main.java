package org.example;

import org.example.config.AppConfig;
import org.example.demo.ErrorScenarioRunner;
import org.example.exception.AppException;
import org.example.metrics.PerformanceMonitor;
import org.example.pipeline.AnalysisOutcome;
import org.example.pipeline.IrisPcaPipeline;
import org.example.service.ChartService;
import org.example.service.IrisDataLoader;
import org.example.ui.ResultsWindow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;


import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.List;

/**
 * Uygulama giriş noktası.
 * <pre>
 * Kullanım: Main [veri_dosyası] [bileşen_sayısı] [--hata-senaryolari-yok] [--arayuz-yok]
 *   veri_dosyası   : varsayılan classpath:data/iris.csv
 *   bileşen_sayısı : varsayılan 2
 * </pre>
 * Analiz bittiğinde sonuçlar masaüstü arayüzünde ({@link ResultsWindow}) gösterilir.
 */
public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static final Path OUTPUT_DIR = Path.of("output");
    private static final Path LOG_DIR = Path.of("logs");

    public static void main(String[] args) {
        List<String> argList = List.of(args);
        String source = args.length > 0 && !args[0].startsWith("--") ? args[0] : IrisDataLoader.DEFAULT_RESOURCE;
        int components = args.length > 1 && !args[1].startsWith("--") ? Integer.parseInt(args[1]) : 2;
        boolean runErrorScenarios = !argList.contains("--hata-senaryolari-yok");
        boolean showWindow = !argList.contains("--arayuz-yok") && !GraphicsEnvironment.isHeadless();

        log.info("Uygulama başlatılıyor (kaynak={}, bileşen={})", source, components);

        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            IrisPcaPipeline pipeline = context.getBean(IrisPcaPipeline.class);
            PerformanceMonitor monitor = context.getBean(PerformanceMonitor.class);
            ChartService charts = context.getBean(ChartService.class);

            AnalysisOutcome outcome = pipeline.run(source, components, OUTPUT_DIR);

            if (runErrorScenarios) {
                IrisDataLoader loader = context.getBean(IrisDataLoader.class);
                context.getBean(ErrorScenarioRunner.class).runAll(loader.load(source));
            }

            monitor.printReport();
            monitor.exportCsv(OUTPUT_DIR.resolve("performance_metrics.csv"));
            monitor.exportReport(OUTPUT_DIR.resolve("performance_report.txt"));
            charts.createPerformanceChart(monitor.snapshot(), OUTPUT_DIR);

            log.info("Uygulama başarıyla tamamlandı. Çıktılar: {}, loglar: {}",
                    OUTPUT_DIR.toAbsolutePath(), LOG_DIR.toAbsolutePath());

            if (showWindow) {
                log.info("Sonuç arayüzü açılıyor...");
                SwingUtilities.invokeAndWait(() -> ResultsWindow.open(outcome, monitor, charts, OUTPUT_DIR, LOG_DIR));
            }
        } catch (AppException e) {
            log.error("Uygulama hata ile sonlandı: {}", e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            log.error("Performans raporu yazılamadı", e);
            System.exit(2);
        } catch (InterruptedException | InvocationTargetException e) {
            log.error("Arayüz açılamadı", e);
            System.exit(3);
        }
    }
}
