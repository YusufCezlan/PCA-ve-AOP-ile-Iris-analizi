# Iris PCA + AOP – Tüm Kaynak Kod

Projedeki tüm kaynak dosyalar, okunma sırasına göre tek dosyada toplanmıştır.
Iris veri dosyası (`src/main/resources/data/iris.csv`, 150 satır) yer kaplamaması için eklenmemiştir.

## İçindekiler

1. [pom.xml](#1-pomxml) – Maven bağımlılıkları
2. [Main.java](#2-mainjava) – Giriş noktası
3. [AppConfig.java](#3-appconfigjava) – Spring ve AOP yapılandırması
4. [Timed.java](#4-timedjava) – AOP anotasyonu: zamanlama
5. [LogStep.java](#5-logstepjava) – AOP anotasyonu: adım loglama
6. [ValidateData.java](#6-validatedatajava) – AOP anotasyonu: veri doğrulama
7. [Pointcuts.java](#7-pointcutsjava) – Ortak pointcut tanımları
8. [ExceptionHandlingAspect.java](#8-exceptionhandlingaspectjava) – Aspect 1: hata yönetimi
9. [PerformanceAspect.java](#9-performanceaspectjava) – Aspect 2: zamanlama ve performans
10. [LoggingAspect.java](#10-loggingaspectjava) – Aspect 3: işlem adımı loglama
11. [ValidationAspect.java](#11-validationaspectjava) – Aspect 4: veri doğrulama
12. [DataValidator.java](#12-datavalidatorjava) – Doğrulama kuralları
13. [MethodMetrics.java](#13-methodmetricsjava) – Metod metrikleri
14. [PerformanceMonitor.java](#14-performancemonitorjava) – Performans metriklerinin toplanması
15. [IrisPcaPipeline.java](#15-irispcapipelinejava) – Uçtan uca iş akışı
16. [AnalysisOutcome.java](#16-analysisoutcomejava) – İş akışı sonucu
17. [IrisDataLoader.java](#17-irisdataloaderjava) – Veri setinin yüklenmesi
18. [DatasetExplorer.java](#18-datasetexplorerjava) – Veri setinin kapsamı
19. [DataPreprocessor.java](#19-datapreprocessorjava) – Ön işleme
20. [LinearAlgebraService.java](#20-linearalgebraservicejava) – Matris işlemleri
21. [PcaService.java](#21-pcaservicejava) – PCA analizi
22. [ChartService.java](#22-chartservicejava) – Görselleştirme
23. [ResultExporter.java](#23-resultexporterjava) – CSV çıktıları
24. [IrisSample.java](#24-irissamplejava) – Model
25. [IrisDataset.java](#25-irisdatasetjava) – Model
26. [FeatureStatistics.java](#26-featurestatisticsjava) – Model
27. [DatasetSummary.java](#27-datasetsummaryjava) – Model
28. [PreprocessedData.java](#28-preprocesseddatajava) – Model
29. [EigenPair.java](#29-eigenpairjava) – Model
30. [PcaResult.java](#30-pcaresultjava) – Model
31. [AppException.java](#31-appexceptionjava) – Hata sınıfı
32. [DataLoadException.java](#32-dataloadexceptionjava) – Hata sınıfı
33. [DataValidationException.java](#33-datavalidationexceptionjava) – Hata sınıfı
34. [PcaComputationException.java](#34-pcacomputationexceptionjava) – Hata sınıfı
35. [ErrorScenarioRunner.java](#35-errorscenariorunnerjava) – Hata senaryoları
36. [Stats.java](#36-statsjava) – Yardımcı: istatistik
37. [ArgFormatter.java](#37-argformatterjava) – Yardımcı: log biçimlendirme
38. [ConsoleReportPrinter.java](#38-consolereportprinterjava) – Yardımcı: konsol raporu
39. [ResultsWindow.java](#39-resultswindowjava) – Masaüstü arayüzü
40. [logback.xml](#40-logbackxml) – Log yapılandırması
41. [IrisPcaAopTest.java](#41-irispcaaoptestjava) – Birim testleri

---

## 1. pom.xml

**Maven bağımlılıkları** — `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>nesne_odev_cld</artifactId>
    <version>1.0-SNAPSHOT</version>
    <name>Iris PCA with AOP</name>
    <description>Iris veri seti uzerinde PCA uygulamasi ve Spring AOP ile izleme, loglama, dogrulama ve performans analizi</description>

    <properties>
        <maven.compiler.release>26</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

        <spring.version>7.0.1</spring.version>
        <aspectj.version>1.9.25</aspectj.version>
        <commons-math.version>3.6.1</commons-math.version>
        <xchart.version>3.8.8</xchart.version>
        <flatlaf.version>3.6</flatlaf.version>
        <slf4j.version>2.0.17</slf4j.version>
        <logback.version>1.5.18</logback.version>
        <junit.version>5.13.4</junit.version>

        <exec.mainClass>org.example.Main</exec.mainClass>
    </properties>

    <dependencies>
        <!-- Spring IoC + AOP (proxy tabanli aspect'ler) -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>${spring.version}</version>
        </dependency>
        <!-- @Aspect, @Around, @Pointcut anotasyonlari ve pointcut ifadeleri -->
        <dependency>
            <groupId>org.aspectj</groupId>
            <artifactId>aspectjweaver</artifactId>
            <version>${aspectj.version}</version>
        </dependency>

        <!-- Ozdeger / ozvektor ayrisimi (EigenDecomposition) -->
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-math3</artifactId>
            <version>${commons-math.version}</version>
        </dependency>

        <!-- Grafikler (PNG olarak kaydedilir) -->
        <dependency>
            <groupId>org.knowm.xchart</groupId>
            <artifactId>xchart</artifactId>
            <version>${xchart.version}</version>
        </dependency>

        <!-- Masaüstü arayüzü için modern Swing teması -->
        <dependency>
            <groupId>com.formdev</groupId>
            <artifactId>flatlaf</artifactId>
            <version>${flatlaf.version}</version>
        </dependency>

        <!-- Loglama -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>${slf4j.version}</version>
        </dependency>
        <dependency>
            <groupId>ch.qos.logback</groupId>
            <artifactId>logback-classic</artifactId>
            <version>${logback.version}</version>
        </dependency>

        <!-- Testler -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.14.0</version>
                <configuration>
                    <parameters>true</parameters>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.3</version>
            </plugin>
            <!-- mvn compile exec:java ile calistirmak icin -->
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.1</version>
                <configuration>
                    <mainClass>${exec.mainClass}</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 2. Main.java

**Giriş noktası** — `src/main/java/org/example/Main.java`

```java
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
```

---

## 3. AppConfig.java

**Spring ve AOP yapılandırması** — `src/main/java/org/example/config/AppConfig.java`

```java
package org.example.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring yapılandırması.
 * {@code @EnableAspectJAutoProxy} ile @Aspect sınıfları devreye girer; Spring her servis
 * bean'i için bir proxy (CGLIB alt sınıfı) üretir ve metod çağrılarını aspect'lerden geçirir.
 */
@Configuration
@ComponentScan("org.example")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AppConfig {
}
```

---

## 4. Timed.java

**AOP anotasyonu: zamanlama** — `src/main/java/org/example/annotation/Timed.java`

```java
package org.example.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * İşaretlenen metodun çalışma süresi, CPU süresi ve bellek kullanımı
 * {@code PerformanceAspect} tarafından ölçülür.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Timed {

    /** Bu süreyi (ms) aşan çağrılar WARN seviyesinde "yavaş" olarak loglanır. */
    long warnThresholdMs() default 500;
}
```

---

## 5. LogStep.java

**AOP anotasyonu: adım loglama** — `src/main/java/org/example/annotation/LogStep.java`

```java
package org.example.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Metodu, loglarda numaralandırılmış bir "işlem adımı" olarak gösterir.
 * {@code LoggingAspect} adımın başlangıcını, bitişini ve sonucunu loglar.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogStep {

    /** Adımın okunabilir açıklaması, örn. "Veri seti yükleniyor". */
    String value();
}
```

---

## 6. ValidateData.java

**AOP anotasyonu: veri doğrulama** — `src/main/java/org/example/annotation/ValidateData.java`

```java
package org.example.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Metodun argümanları (ön koşul) ve/veya dönüş değeri (son koşul)
 * {@code ValidationAspect} tarafından doğrulanır.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidateData {

    /** Neyin doğrulanacağı. */
    Mode value() default Mode.BOTH;

    enum Mode {
        /** Yalnızca metoda gelen argümanlar. */
        ARGUMENTS,
        /** Yalnızca metodun döndürdüğü değer. */
        RESULT,
        /** Hem argümanlar hem dönüş değeri. */
        BOTH
    }
}
```

---

## 7. Pointcuts.java

**Ortak pointcut tanımları** — `src/main/java/org/example/aspect/Pointcuts.java`

```java
package org.example.aspect;

import org.aspectj.lang.annotation.Pointcut;

/**
 * Aspect'lerin ortak kullandığı isimlendirilmiş pointcut tanımları.
 * Diğer aspect'ler bunlara tam nitelikli adla başvurur, örn.
 * {@code "org.example.aspect.Pointcuts.applicationLayer()"}.
 */
public class Pointcuts {

    /** Servis katmanındaki tüm metodlar. */
    @Pointcut("within(org.example.service..*)")
    public void serviceLayer() {
    }

    /** İş akışı (pipeline) katmanındaki tüm metodlar. */
    @Pointcut("within(org.example.pipeline..*)")
    public void pipelineLayer() {
    }

    /** Uygulama katmanı = servis + iş akışı. */
    @Pointcut("serviceLayer() || pipelineLayer()")
    public void applicationLayer() {
    }

    /** Servis katmanındaki public metodların çalıştırılması. */
    @Pointcut("execution(public * org.example.service..*.*(..))")
    public void publicServiceMethod() {
    }
}
```

---

## 8. ExceptionHandlingAspect.java

**Aspect 1: hata yönetimi** — `src/main/java/org/example/aspect/ExceptionHandlingAspect.java`

```java
package org.example.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.exception.AppException;
import org.example.exception.DataValidationException;
import org.example.exception.PcaComputationException;
import org.example.metrics.PerformanceMonitor;
import org.example.support.ArgFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * HATA YÖNETİMİ aspect'i (en dış katman, @Order(1)).
 * <ul>
 *     <li>Uygulama katmanındaki her hatayı tek bir yerde, bağlamıyla (metod, argümanlar) loglar.</li>
 *     <li>Hata türlerini {@link PerformanceMonitor}'a sayar.</li>
 *     <li>Beklenmeyen çalışma zamanı hatalarını (örn. ArrayIndexOutOfBounds) alan hatasına
 *         ({@link PcaComputationException}) çevirir; böylece çağıran taraf tek bir hata
 *         hiyerarşisiyle ({@link AppException}) çalışır.</li>
 *     <li>Bir hata iç içe çağrılardan yukarı çıkarken yalnızca ilk yakalandığı yerde loglanır.</li>
 * </ul>
 * Servis sınıflarında hiçbir try/catch bloğu bulunmaz; hata yönetimi tamamen buradadır.
 */
@Aspect
@Component
@Order(1)
public class ExceptionHandlingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

    private final PerformanceMonitor monitor;

    public ExceptionHandlingAspect(PerformanceMonitor monitor) {
        this.monitor = monitor;
    }

    @Around("org.example.aspect.Pointcuts.applicationLayer()")
    public Object handleExceptions(ProceedingJoinPoint pjp) throws Throwable {
        try {
            return pjp.proceed();
        } catch (AppException e) {
            if (!e.isHandled()) {
                logAppException(pjp, e);
                monitor.recordError(e);
                e.markHandled();
            }
            throw e;
        } catch (RuntimeException e) {
            String method = ArgFormatter.shortSignature(pjp);
            log.error("BEKLENMEYEN HATA | metod={} | argümanlar=[{}] | {}: {}",
                    method, ArgFormatter.args(pjp.getArgs()), e.getClass().getSimpleName(), e.getMessage(), e);
            monitor.recordError(e);
            PcaComputationException wrapped =
                    new PcaComputationException(method + " çalışırken beklenmeyen hata: " + e, e);
            wrapped.markHandled();
            throw wrapped;
        }
    }

    private static void logAppException(ProceedingJoinPoint pjp, AppException e) {
        String method = ArgFormatter.shortSignature(pjp);
        if (e instanceof DataValidationException ve) {
            log.error("DOĞRULAMA HATASI | metod={} | {} ihlal", method, ve.violations().size());
            ve.violations().forEach(v -> log.error("    - {}", v));
        } else {
            log.error("UYGULAMA HATASI | metod={} | argümanlar=[{}] | {}: {}",
                    method, ArgFormatter.args(pjp.getArgs()), e.getClass().getSimpleName(), e.getMessage());
        }
        if (e.getCause() != null) {
            log.debug("Hatanın kök nedeni:", e.getCause());
        }
    }
}
```

---

## 9. PerformanceAspect.java

**Aspect 2: zamanlama ve performans** — `src/main/java/org/example/aspect/PerformanceAspect.java`

```java
package org.example.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.annotation.Timed;
import org.example.metrics.PerformanceMonitor;
import org.example.support.ArgFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

/**
 * ZAMANLAMA ve PERFORMANS METRİKLERİ aspect'i (@Order(2)).
 * {@link Timed} ile işaretli her metod için şunları ölçer:
 * <ul>
 *     <li>Duvar saati süresi (System.nanoTime)</li>
 *     <li>Thread CPU süresi (ThreadMXBean)</li>
 *     <li>Thread'in ayırdığı bellek miktarı (com.sun.management.ThreadMXBean)</li>
 *     <li>Başarılı / başarısız çağrı</li>
 * </ul>
 * Ölçümler {@link PerformanceMonitor}'da toplanır ve "PERFORMANCE" logger'ı ile
 * ayrı bir log dosyasına yazılır. Eşik süresini aşan çağrılar WARN olarak işaretlenir.
 */
@Aspect
@Component
@Order(2)
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);
    private static final Logger perfLog = LoggerFactory.getLogger("PERFORMANCE");

    private final PerformanceMonitor monitor;
    private final ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
    private final com.sun.management.ThreadMXBean allocationBean =
            threadBean instanceof com.sun.management.ThreadMXBean b ? b : null;

    public PerformanceAspect(PerformanceMonitor monitor) {
        this.monitor = monitor;
    }

    @Around("@annotation(timed)")
    public Object measure(ProceedingJoinPoint pjp, Timed timed) throws Throwable {
        String method = ArgFormatter.shortSignature(pjp);
        long cpuStart = cpuTime();
        long allocStart = allocatedBytes();
        long start = System.nanoTime();
        boolean success = false;
        try {
            Object result = pjp.proceed();
            success = true;
            return result;
        } finally {
            long elapsed = System.nanoTime() - start;
            long cpu = cpuTime() - cpuStart;
            long allocated = allocatedBytes() - allocStart;
            monitor.recordCall(method, elapsed, cpu, allocated, success);

            double ms = elapsed / 1e6;
            perfLog.info("{} | süre={} ms | cpu={} ms | bellek={} KB | durum={}",
                    method, String.format("%.3f", ms), String.format("%.3f", cpu / 1e6),
                    String.format("%.1f", allocated / 1024.0), success ? "BAŞARILI" : "HATA");
            if (ms > timed.warnThresholdMs()) {
                log.warn("YAVAŞ ÇAĞRI: {} {} ms sürdü (eşik {} ms)",
                        method, String.format("%.1f", ms), timed.warnThresholdMs());
            }
        }
    }

    private long cpuTime() {
        return threadBean.isCurrentThreadCpuTimeSupported() ? threadBean.getCurrentThreadCpuTime() : 0;
    }

    private long allocatedBytes() {
        return allocationBean != null && allocationBean.isThreadAllocatedMemorySupported()
                ? allocationBean.getCurrentThreadAllocatedBytes() : 0;
    }
}
```

---

## 10. LoggingAspect.java

**Aspect 3: işlem adımı loglama** — `src/main/java/org/example/aspect/LoggingAspect.java`

```java
package org.example.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.example.annotation.LogStep;
import org.example.support.ArgFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * İŞLEM ADIMLARININ LOGLANMASI aspect'i (@Order(3)).
 * <ul>
 *     <li>{@link LogStep} ile işaretli metodları numaralı adım olarak INFO seviyesinde loglar
 *         (başladı / tamamlandı / başarısız). Adım numarası MDC'ye konur ve log
 *         desenindeki {@code %X{step}} alanında görünür.</li>
 *     <li>Servis katmanındaki tüm public metod girişlerini ve dönüş değerlerini
 *         DEBUG seviyesinde loglar (iz/trace).</li>
 * </ul>
 */
@Aspect
@Component
@Order(3)
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    private static final String MDC_STEP = "step";

    private final AtomicInteger stepCounter = new AtomicInteger();

    @Around("@annotation(logStep)")
    public Object logStep(ProceedingJoinPoint pjp, LogStep logStep) throws Throwable {
        int step = stepCounter.incrementAndGet();
        String previousStep = MDC.get(MDC_STEP);
        MDC.put(MDC_STEP, "adım-" + step);
        long start = System.nanoTime();

        log.info("[ADIM {}] BAŞLADI    : {} ({})", step, logStep.value(), ArgFormatter.shortSignature(pjp));
        try {
            Object result = pjp.proceed();
            log.info("[ADIM {}] TAMAMLANDI : {} -> {} ({} ms)", step, logStep.value(),
                    ArgFormatter.value(result), String.format("%.2f", (System.nanoTime() - start) / 1e6));
            return result;
        } catch (Throwable t) {
            log.warn("[ADIM {}] BAŞARISIZ  : {} -> {}: {}", step, logStep.value(),
                    t.getClass().getSimpleName(), t.getMessage());
            throw t;
        } finally {
            if (previousStep == null) {
                MDC.remove(MDC_STEP);
            } else {
                MDC.put(MDC_STEP, previousStep);
            }
        }
    }

    @Before("org.example.aspect.Pointcuts.publicServiceMethod()")
    public void logEntry(JoinPoint jp) {
        if (log.isDebugEnabled()) {
            log.debug("--> {}({})", ArgFormatter.shortSignature(jp), ArgFormatter.args(jp.getArgs()));
        }
    }

    @AfterReturning(pointcut = "org.example.aspect.Pointcuts.publicServiceMethod()", returning = "result")
    public void logExit(JoinPoint jp, Object result) {
        if (log.isDebugEnabled()) {
            log.debug("<-- {} = {}", ArgFormatter.shortSignature(jp), ArgFormatter.value(result));
        }
    }
}
```

---

## 11. ValidationAspect.java

**Aspect 4: veri doğrulama** — `src/main/java/org/example/aspect/ValidationAspect.java`

```java
package org.example.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.annotation.ValidateData;
import org.example.exception.DataValidationException;
import org.example.metrics.PerformanceMonitor;
import org.example.support.ArgFormatter;
import org.example.validation.DataValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * VERİ DOĞRULAMA aspect'i (en iç katman, @Order(4)).
 * {@link ValidateData} ile işaretli metodlarda:
 * <ul>
 *     <li>Metod çalışmadan ÖNCE argümanları doğrular (ön koşul / precondition).</li>
 *     <li>Metod çalıştıktan SONRA dönüş değerini doğrular (son koşul / postcondition).</li>
 * </ul>
 * İhlal varsa {@link DataValidationException} fırlatılır; geçersiz veri ile metod hiç çalışmaz.
 */
@Aspect
@Component
@Order(4)
public class ValidationAspect {

    private static final Logger log = LoggerFactory.getLogger(ValidationAspect.class);

    private final DataValidator validator;
    private final PerformanceMonitor monitor;

    public ValidationAspect(DataValidator validator, PerformanceMonitor monitor) {
        this.validator = validator;
        this.monitor = monitor;
    }

    @Around("@annotation(validateData)")
    public Object validate(ProceedingJoinPoint pjp, ValidateData validateData) throws Throwable {
        String method = ArgFormatter.shortSignature(pjp);
        ValidateData.Mode mode = validateData.value();

        if (mode != ValidateData.Mode.RESULT) {
            check(method + " argüman", validator.validateArguments(pjp.getArgs()));
            log.debug("Ön koşul doğrulaması geçti: {}", method);
        }

        Object result = pjp.proceed();

        if (mode != ValidateData.Mode.ARGUMENTS) {
            check(method + " sonuç", validator.validateResult(result));
            log.debug("Son koşul doğrulaması geçti: {}", method);
        }
        return result;
    }

    private void check(String context, List<String> violations) {
        boolean passed = violations.isEmpty();
        monitor.recordValidation(passed);
        if (!passed) {
            throw new DataValidationException(context, violations);
        }
    }
}
```

---

## 12. DataValidator.java

**Doğrulama kuralları** — `src/main/java/org/example/validation/DataValidator.java`

```java
package org.example.validation;

import org.example.model.IrisDataset;
import org.example.model.IrisSample;
import org.example.model.PcaResult;
import org.example.model.PreprocessedData;
import org.example.support.Stats;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Doğrulama kuralları. {@code ValidationAspect} metod argümanlarını ve dönüş
 * değerlerini buraya gönderir; her metod ihlal mesajlarının listesini döndürür
 * (boş liste = geçerli).
 */
@Component
public class DataValidator {

    private static final double TOLERANCE = 1e-6;
    private static final int MAX_REPORTED = 5;

    /** Tüm argümanları tek tek ve birlikte (çapraz kurallar) doğrular. */
    public List<String> validateArguments(Object[] args) {
        List<String> violations = new ArrayList<>();
        PreprocessedData preprocessed = null;
        for (Object arg : args) {
            if (arg == null) {
                violations.add("argüman null olamaz");
            } else if (arg instanceof IrisDataset ds) {
                violations.addAll(validateDataset(ds));
            } else if (arg instanceof PreprocessedData pd) {
                violations.addAll(validatePreprocessed(pd, false));
                preprocessed = pd;
            }
        }
        // Çapraz kural: bileşen sayısı 1 ile özellik sayısı arasında olmalı
        if (preprocessed != null) {
            for (Object arg : args) {
                if (arg instanceof Integer k && (k < 1 || k > preprocessed.columns())) {
                    violations.add("bileşen sayısı 1 ile " + preprocessed.columns() + " arasında olmalı, verilen: " + k);
                }
            }
        }
        return violations;
    }

    /** Dönüş değerini (son koşul) doğrular. */
    public List<String> validateResult(Object result) {
        return switch (result) {
            case null -> List.of("dönüş değeri null");
            case IrisDataset ds -> validateDataset(ds);
            case PreprocessedData pd -> validatePreprocessed(pd, true);
            case PcaResult pr -> validatePcaResult(pr);
            default -> List.of();
        };
    }

    public List<String> validateDataset(IrisDataset ds) {
        List<String> v = new ArrayList<>();
        if (ds.size() == 0) {
            v.add("veri seti boş");
            return v;
        }
        Set<String> classes = new HashSet<>();
        int index = 0;
        for (IrisSample s : ds.samples()) {
            index++;
            if (s.species() == null || s.species().isBlank()) {
                addLimited(v, "satır " + index + ": tür (species) etiketi boş");
            } else {
                classes.add(s.species());
            }
            double[] f = s.features();
            for (int j = 0; j < f.length; j++) {
                if (Double.isInfinite(f[j])) {
                    addLimited(v, "satır " + index + ": " + IrisDataset.FEATURE_NAMES.get(j) + " sonsuz değer");
                } else if (f[j] < 0) {
                    addLimited(v, "satır " + index + ": " + IrisDataset.FEATURE_NAMES.get(j)
                            + " negatif olamaz (" + f[j] + ")");
                }
            }
        }
        if (classes.size() < 2) {
            v.add("en az 2 farklı sınıf olmalı, bulunan: " + classes.size());
        }
        if (ds.size() <= ds.featureCount()) {
            v.add("örnek sayısı (" + ds.size() + ") özellik sayısından (" + ds.featureCount() + ") büyük olmalı");
        }
        return v;
    }

    /**
     * @param checkStandardized true ise her sütunun ortalamasının ~0 ve
     *                          standart sapmasının ~1 olduğu da kontrol edilir
     */
    public List<String> validatePreprocessed(PreprocessedData pd, boolean checkStandardized) {
        List<String> v = new ArrayList<>();
        double[][] x = pd.standardized();
        if (x.length == 0) {
            v.add("standartlaştırılmış matris boş");
            return v;
        }
        int d = x[0].length;
        for (int i = 0; i < x.length; i++) {
            if (x[i].length != d) {
                addLimited(v, "satır " + (i + 1) + " sütun sayısı tutarsız");
                continue;
            }
            for (int j = 0; j < d; j++) {
                if (!Double.isFinite(x[i][j])) {
                    addLimited(v, "satır " + (i + 1) + ", sütun " + (j + 1) + ": sonlu olmayan değer (" + x[i][j] + ")");
                }
            }
        }
        if (pd.labels().size() != x.length) {
            v.add("etiket sayısı (" + pd.labels().size() + ") satır sayısıyla (" + x.length + ") uyuşmuyor");
        }
        if (checkStandardized && v.isEmpty()) {
            for (int j = 0; j < d; j++) {
                double[] col = Stats.column(x, j);
                double mean = Stats.mean(col);
                double std = Stats.sampleStdDev(col);
                if (Math.abs(mean) > TOLERANCE || Math.abs(std - 1) > TOLERANCE) {
                    v.add(pd.featureNames().get(j) + " standartlaştırılmamış (ortalama=" + mean + ", std=" + std + ")");
                }
            }
        }
        return v;
    }

    /** PCA'nın matematiksel doğruluğunu kontrol eden son koşullar. */
    public List<String> validatePcaResult(PcaResult r) {
        List<String> v = new ArrayList<>();
        double[] ev = r.eigenvalues();
        for (int i = 0; i < ev.length; i++) {
            if (ev[i] < -TOLERANCE) {
                v.add("PC" + (i + 1) + " özdeğeri negatif: " + ev[i]);
            }
            if (i > 0 && ev[i] > ev[i - 1] + TOLERANCE) {
                v.add("özdeğerler büyükten küçüğe sıralı değil");
            }
        }
        double ratioSum = 0;
        for (double ratio : r.explainedVarianceRatio()) {
            ratioSum += ratio;
        }
        if (Math.abs(ratioSum - 1) > TOLERANCE) {
            v.add("açıklanan varyans oranlarının toplamı 1 değil: " + ratioSum);
        }
        // Bileşenler birim uzunlukta ve birbirine dik (ortonormal) olmalı: W W^T = I
        double[][] w = r.components();
        for (int a = 0; a < w.length; a++) {
            for (int b = a; b < w.length; b++) {
                double dot = 0;
                for (int j = 0; j < w[a].length; j++) {
                    dot += w[a][j] * w[b][j];
                }
                double expected = a == b ? 1 : 0;
                if (Math.abs(dot - expected) > TOLERANCE) {
                    v.add("PC" + (a + 1) + "·PC" + (b + 1) + " = " + dot + " (beklenen " + expected + ")");
                }
            }
        }
        if (r.projected().length != r.labels().size()) {
            v.add("izdüşüm satır sayısı etiket sayısıyla uyuşmuyor");
        }
        return v;
    }

    private static void addLimited(List<String> v, String message) {
        if (v.size() < MAX_REPORTED) {
            v.add(message);
        } else if (v.size() == MAX_REPORTED) {
            v.add("... (diğer ihlaller kısaltıldı)");
        }
    }
}
```

---

## 13. MethodMetrics.java

**Metod metrikleri** — `src/main/java/org/example/metrics/MethodMetrics.java`

```java
package org.example.metrics;

/**
 * Bir metodun toplanmış performans metrikleri (değiştirilemez anlık görüntü).
 *
 * @param totalNanos     duvar saati (wall-clock) toplam süresi
 * @param totalCpuNanos  thread CPU süresi toplamı
 * @param totalAllocated thread tarafından ayrılan toplam bellek (byte)
 */
public record MethodMetrics(String methodName,
                            long callCount,
                            long failureCount,
                            long totalNanos,
                            long minNanos,
                            long maxNanos,
                            long totalCpuNanos,
                            long totalAllocated) {

    public static MethodMetrics first(String name, long nanos, long cpu, long alloc, boolean success) {
        return new MethodMetrics(name, 1, success ? 0 : 1, nanos, nanos, nanos, cpu, alloc);
    }

    public MethodMetrics plus(long nanos, long cpu, long alloc, boolean success) {
        return new MethodMetrics(methodName,
                callCount + 1,
                failureCount + (success ? 0 : 1),
                totalNanos + nanos,
                Math.min(minNanos, nanos),
                Math.max(maxNanos, nanos),
                totalCpuNanos + cpu,
                totalAllocated + alloc);
    }

    public double averageMillis() {
        return totalNanos / 1e6 / callCount;
    }

    public double minMillis() {
        return minNanos / 1e6;
    }

    public double maxMillis() {
        return maxNanos / 1e6;
    }

    public double totalMillis() {
        return totalNanos / 1e6;
    }

    public double cpuMillis() {
        return totalCpuNanos / 1e6;
    }

    public double allocatedKb() {
        return totalAllocated / 1024.0;
    }

    public double successRate() {
        return 100.0 * (callCount - failureCount) / callCount;
    }
}
```

---

## 14. PerformanceMonitor.java

**Performans metriklerinin toplanması** — `src/main/java/org/example/metrics/PerformanceMonitor.java`

```java
package org.example.metrics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Aspect'lerin topladığı tüm metrikleri merkezi olarak saklar ve raporlar:
 * metod süreleri, CPU süresi, bellek tahsisi, hata sayıları ve doğrulama istatistikleri.
 * Thread-safe'tir.
 */
@Component
public class PerformanceMonitor {

    private static final Logger perfLog = LoggerFactory.getLogger("PERFORMANCE");

    private final Map<String, MethodMetrics> metrics = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> errorsByType = new ConcurrentHashMap<>();
    private final AtomicLong validationChecks = new AtomicLong();
    private final AtomicLong validationFailures = new AtomicLong();

    public void recordCall(String method, long nanos, long cpuNanos, long allocatedBytes, boolean success) {
        metrics.merge(method,
                MethodMetrics.first(method, nanos, cpuNanos, allocatedBytes, success),
                (old, ignored) -> old.plus(nanos, cpuNanos, allocatedBytes, success));
    }

    public void recordError(Throwable error) {
        errorsByType.computeIfAbsent(error.getClass().getSimpleName(), k -> new AtomicLong()).incrementAndGet();
    }

    public void recordValidation(boolean passed) {
        validationChecks.incrementAndGet();
        if (!passed) {
            validationFailures.incrementAndGet();
        }
    }

    public Collection<MethodMetrics> snapshot() {
        return List.copyOf(metrics.values());
    }

    public Map<String, Long> errorCounts() {
        Map<String, Long> copy = new java.util.TreeMap<>();
        errorsByType.forEach((k, v) -> copy.put(k, v.get()));
        return copy;
    }

    public long validationChecks() {
        return validationChecks.get();
    }

    public long validationFailures() {
        return validationFailures.get();
    }

    public void reset() {
        metrics.clear();
        errorsByType.clear();
        validationChecks.set(0);
        validationFailures.set(0);
    }

    /** Okunabilir rapor metnini oluşturur. */
    public String buildReport() {
        List<MethodMetrics> rows = new ArrayList<>(metrics.values());
        rows.sort(Comparator.comparingLong(MethodMetrics::totalNanos).reversed());

        String line = "-".repeat(132);
        StringBuilder sb = new StringBuilder();
        sb.append('\n').append("PERFORMANS RAPORU (AOP @Timed)  -  ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append('\n');
        sb.append(line).append('\n');
        sb.append(String.format(Locale.ROOT, "%-46s %6s %6s %9s %10s %10s %10s %11s %11s %8s%n",
                "Metod", "Çağrı", "Hata", "Başarı%", "Ort.(ms)", "Min(ms)", "Maks(ms)", "Toplam(ms)", "CPU(ms)", "Bellek KB"));
        sb.append(line).append('\n');
        for (MethodMetrics m : rows) {
            sb.append(String.format(Locale.ROOT, "%-46s %6d %6d %9.1f %10.3f %10.3f %10.3f %11.3f %11.3f %8.1f%n",
                    m.methodName(), m.callCount(), m.failureCount(), m.successRate(), m.averageMillis(),
                    m.minMillis(), m.maxMillis(), m.totalMillis(), m.cpuMillis(), m.allocatedKb()));
        }
        sb.append(line).append('\n');

        long calls = rows.stream().mapToLong(MethodMetrics::callCount).sum();
        long failures = rows.stream().mapToLong(MethodMetrics::failureCount).sum();
        sb.append(String.format("Toplam ölçülen çağrı: %d, başarısız: %d%n", calls, failures));
        sb.append(String.format("Doğrulama kontrolü: %d, başarısız doğrulama: %d%n",
                validationChecks.get(), validationFailures.get()));
        sb.append("Hata türlerine göre dağılım: ").append(errorCounts().isEmpty() ? "yok" : errorCounts()).append('\n');
        Runtime rt = Runtime.getRuntime();
        sb.append(String.format("JVM heap: kullanılan %.1f MB / toplam %.1f MB / maks %.1f MB%n",
                (rt.totalMemory() - rt.freeMemory()) / 1048576.0, rt.totalMemory() / 1048576.0, rt.maxMemory() / 1048576.0));
        sb.append("Not: İç içe çağrılarda dış metodun süresi iç metodların süresini de kapsar.\n");
        return sb.toString();
    }

    public void printReport() {
        String report = buildReport();
        System.out.println(report);
        perfLog.info(report);
    }

    public void exportCsv(Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        List<String> lines = new ArrayList<>();
        lines.add("method,calls,failures,avg_ms,min_ms,max_ms,total_ms,cpu_ms,allocated_kb");
        for (MethodMetrics m : metrics.values()) {
            lines.add(String.format(Locale.ROOT, "%s,%d,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.1f",
                    m.methodName(), m.callCount(), m.failureCount(), m.averageMillis(), m.minMillis(),
                    m.maxMillis(), m.totalMillis(), m.cpuMillis(), m.allocatedKb()));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    public void exportReport(Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.writeString(file, buildReport(), StandardCharsets.UTF_8);
    }
}
```

---

## 15. IrisPcaPipeline.java

**Uçtan uca iş akışı** — `src/main/java/org/example/pipeline/IrisPcaPipeline.java`

```java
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
```

---

## 16. AnalysisOutcome.java

**İş akışı sonucu** — `src/main/java/org/example/pipeline/AnalysisOutcome.java`

```java
package org.example.pipeline;

import org.example.model.DatasetSummary;
import org.example.model.PcaResult;

import java.nio.file.Path;
import java.util.List;

/** İş akışının sonucu: veri seti özeti, PCA sonucu ve oluşturulan dosyalar. */
public record AnalysisOutcome(DatasetSummary summary, PcaResult pcaResult, List<Path> files) {

    @Override
    public String toString() {
        return "AnalysisOutcome[" + pcaResult + ", " + files.size() + " dosya]";
    }
}
```

---

## 17. IrisDataLoader.java

**Veri setinin yüklenmesi** — `src/main/java/org/example/service/IrisDataLoader.java`

```java
package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.exception.DataLoadException;
import org.example.model.IrisDataset;
import org.example.model.IrisSample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Iris veri setini CSV dosyasından okur.
 * <p>
 * Kaynak önce dosya sisteminde, bulunamazsa classpath içinde aranır.
 * Eksik değerler ("", "?", "NA") {@link Double#NaN} olarak okunur ve
 * ön işleme adımında doldurulur; bozuk satırlar loglanarak atlanır.
 */
@Service
public class IrisDataLoader {

    public static final String DEFAULT_RESOURCE = "data/iris.csv";

    private static final Logger log = LoggerFactory.getLogger(IrisDataLoader.class);
    private static final Set<String> MISSING_TOKENS = Set.of("", "?", "NA", "NaN", "null");
    private static final int EXPECTED_COLUMNS = 5;

    @LogStep("Veri seti yükleniyor")
    @Timed
    @ValidateData(ValidateData.Mode.RESULT)
    public IrisDataset load(String source) {
        if (source == null || source.isBlank()) {
            throw new DataLoadException("Veri kaynağı belirtilmedi");
        }
        List<String> lines = readLines(source);
        return parse(lines, source);
    }

    private List<String> readLines(String source) {
        try {
            Path path = Path.of(source);
            if (Files.isRegularFile(path)) {
                log.debug("Veri dosya sisteminden okunuyor: {}", path.toAbsolutePath());
                return Files.readAllLines(path, StandardCharsets.UTF_8);
            }
            try (InputStream in = getClass().getClassLoader().getResourceAsStream(source)) {
                if (in == null) {
                    throw new DataLoadException("Veri kaynağı bulunamadı: " + source);
                }
                log.debug("Veri classpath'ten okunuyor: {}", source);
                return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            }
        } catch (IOException e) {
            throw new DataLoadException("Veri kaynağı okunamadı: " + source, e);
        }
    }

    private IrisDataset parse(List<String> lines, String source) {
        List<IrisSample> samples = new ArrayList<>();
        int skipped = 0;

        for (int lineNo = 1; lineNo <= lines.size(); lineNo++) {
            String line = lines.get(lineNo - 1).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (lineNo == 1 && isHeader(line)) {
                log.debug("Başlık satırı atlandı: {}", line);
                continue;
            }

            String[] tokens = line.split(",", -1);
            if (tokens.length != EXPECTED_COLUMNS) {
                log.warn("Satır {} atlandı: {} sütun bekleniyordu, {} bulundu -> '{}'",
                        lineNo, EXPECTED_COLUMNS, tokens.length, line);
                skipped++;
                continue;
            }
            try {
                samples.add(new IrisSample(
                        parseValue(tokens[0]),
                        parseValue(tokens[1]),
                        parseValue(tokens[2]),
                        parseValue(tokens[3]),
                        normalizeSpecies(tokens[4])));
            } catch (NumberFormatException e) {
                log.warn("Satır {} atlandı: sayısal olmayan değer -> '{}'", lineNo, line);
                skipped++;
            }
        }
        log.info("{} satır okundu, {} satır atlandı (kaynak: {})", samples.size(), skipped, source);
        return new IrisDataset(samples, source, skipped);
    }

    private static boolean isHeader(String line) {
        String first = line.split(",", -1)[0].trim();
        return !first.isEmpty() && !Character.isDigit(first.charAt(0)) && !first.startsWith("-");
    }

    private static double parseValue(String token) {
        String t = token.trim();
        return MISSING_TOKENS.contains(t) ? Double.NaN : Double.parseDouble(t);
    }

    /** "Iris-setosa" -> "setosa" */
    private static String normalizeSpecies(String raw) {
        String s = raw.trim();
        return s.regionMatches(true, 0, "Iris-", 0, 5) ? s.substring(5) : s;
    }
}
```

---

## 18. DatasetExplorer.java

**Veri setinin kapsamı** — `src/main/java/org/example/service/DatasetExplorer.java`

```java
package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.model.DatasetSummary;
import org.example.model.FeatureStatistics;
import org.example.model.IrisDataset;
import org.example.model.IrisSample;
import org.example.support.Stats;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Veri setinin hangi verileri kapsadığını çıkarır: sınıf dağılımı,
 * özellik istatistikleri (genel ve tür bazında), korelasyon matrisi,
 * eksik ve tekrarlanan kayıtlar.
 */
@Service
public class DatasetExplorer {

    @LogStep("Veri seti inceleniyor (keşifsel analiz)")
    @Timed
    @ValidateData(ValidateData.Mode.ARGUMENTS)
    public DatasetSummary describe(IrisDataset dataset) {
        double[][] matrix = dataset.toMatrix();

        Map<String, Long> classDistribution = dataset.samples().stream()
                .collect(Collectors.groupingBy(IrisSample::species, LinkedHashMap::new, Collectors.counting()));

        Map<String, List<FeatureStatistics>> bySpecies = new LinkedHashMap<>();
        for (String species : classDistribution.keySet()) {
            double[][] subset = dataset.samples().stream()
                    .filter(s -> s.species().equals(species))
                    .map(IrisSample::features)
                    .toArray(double[][]::new);
            bySpecies.put(species, featureStatistics(subset));
        }

        return new DatasetSummary(
                dataset.size(),
                dataset.featureCount(),
                classDistribution,
                featureStatistics(matrix),
                bySpecies,
                correlationMatrix(matrix),
                countMissing(matrix),
                countDuplicates(dataset),
                dataset.skippedRows());
    }

    private static List<FeatureStatistics> featureStatistics(double[][] matrix) {
        List<FeatureStatistics> result = new ArrayList<>();
        for (int j = 0; j < IrisDataset.FEATURE_NAMES.size(); j++) {
            double[] column = Stats.nonMissing(Stats.column(matrix, j));
            result.add(new FeatureStatistics(
                    IrisDataset.FEATURE_NAMES.get(j),
                    Arrays.stream(column).min().orElse(Double.NaN),
                    Arrays.stream(column).max().orElse(Double.NaN),
                    Stats.mean(column),
                    Stats.median(column),
                    Stats.sampleStdDev(column)));
        }
        return result;
    }

    /** Pearson korelasyon matrisi (eksik değer içeren satırlar dışarıda bırakılır). */
    private static double[][] correlationMatrix(double[][] matrix) {
        double[][] complete = Arrays.stream(matrix)
                .filter(row -> Arrays.stream(row).noneMatch(Double::isNaN))
                .toArray(double[][]::new);
        int d = complete.length == 0 ? 0 : complete[0].length;
        double[][] corr = new double[d][d];
        for (int a = 0; a < d; a++) {
            for (int b = 0; b < d; b++) {
                corr[a][b] = Stats.pearson(Stats.column(complete, a), Stats.column(complete, b));
            }
        }
        return corr;
    }

    private static int countMissing(double[][] matrix) {
        int count = 0;
        for (double[] row : matrix) {
            for (double v : row) {
                if (Double.isNaN(v)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int countDuplicates(IrisDataset dataset) {
        Set<IrisSample> seen = new HashSet<>();
        int duplicates = 0;
        for (IrisSample s : dataset.samples()) {
            if (!seen.add(s)) {
                duplicates++;
            }
        }
        return duplicates;
    }
}
```

---

## 19. DataPreprocessor.java

**Ön işleme** — `src/main/java/org/example/service/DataPreprocessor.java`

```java
package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.exception.DataValidationException;
import org.example.model.IrisDataset;
import org.example.model.PreprocessedData;
import org.example.support.Stats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PCA öncesi ön işleme:
 * <ol>
 *     <li>Eksik değerlerin (NaN) sütun ortalaması ile doldurulması</li>
 *     <li>|z| &gt; 3 olan aykırı değerlerin raporlanması</li>
 *     <li>Z-skor standartlaştırma: z = (x - ortalama) / standart sapma</li>
 * </ol>
 * Standartlaştırma, farklı ölçekteki özelliklerin PCA'da eşit ağırlıkta
 * değerlendirilmesini sağlar (aksi halde varyansı büyük olan özellik baskın olur).
 */
@Service
public class DataPreprocessor {

    private static final Logger log = LoggerFactory.getLogger(DataPreprocessor.class);
    private static final double OUTLIER_Z = 3.0;

    @LogStep("Veri ön işleme (eksik değer, aykırı değer, standartlaştırma)")
    @Timed
    @ValidateData
    public PreprocessedData preprocess(IrisDataset dataset) {
        double[][] x = dataset.toMatrix();
        int n = x.length;
        int d = dataset.featureCount();
        List<String> features = IrisDataset.FEATURE_NAMES;

        imputeMissingWithMean(x, features);

        double[] means = new double[d];
        double[] stds = new double[d];
        for (int j = 0; j < d; j++) {
            double[] col = Stats.column(x, j);
            means[j] = Stats.mean(col);
            stds[j] = Stats.sampleStdDev(col);
            if (!(stds[j] > 1e-12)) {
                throw new DataValidationException("Standartlaştırma",
                        List.of("'" + features.get(j) + "' sütununun varyansı sıfır, standartlaştırılamaz"));
            }
            log.debug("{}: ortalama={}, std={}", features.get(j), fmt(means[j]), fmt(stds[j]));
        }

        double[][] z = new double[n][d];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < d; j++) {
                z[i][j] = (x[i][j] - means[j]) / stds[j];
            }
        }
        reportOutliers(z, features);

        return new PreprocessedData(z, means, stds, dataset.labels(), features);
    }

    private static void imputeMissingWithMean(double[][] x, List<String> features) {
        for (int j = 0; j < features.size(); j++) {
            double[] col = Stats.nonMissing(Stats.column(x, j));
            double mean = Stats.mean(col);
            int filled = 0;
            for (double[] row : x) {
                if (Double.isNaN(row[j])) {
                    row[j] = mean;
                    filled++;
                }
            }
            if (filled > 0) {
                log.info("'{}' sütununda {} eksik değer ortalama ({}) ile dolduruldu",
                        features.get(j), filled, fmt(mean));
            }
        }
    }

    private static void reportOutliers(double[][] z, List<String> features) {
        for (int j = 0; j < features.size(); j++) {
            int count = 0;
            for (double[] row : z) {
                if (Math.abs(row[j]) > OUTLIER_Z) {
                    count++;
                }
            }
            if (count > 0) {
                log.info("'{}' özelliğinde |z| > {} olan {} aykırı değer tespit edildi (veriden çıkarılmadı)",
                        features.get(j), OUTLIER_Z, count);
            }
        }
    }

    private static String fmt(double v) {
        return String.format("%.4f", v);
    }
}
```

---

## 20. LinearAlgebraService.java

**Matris işlemleri** — `src/main/java/org/example/service/LinearAlgebraService.java`

```java
package org.example.service;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.example.annotation.Timed;
import org.example.model.EigenPair;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * PCA'nın kullandığı matris işlemleri. Her işlem ayrı bir bean metodu olduğu için
 * AOP ile ayrı ayrı ölçülür ve performans raporunda alt adım olarak görünür.
 */
@Service
public class LinearAlgebraService {

    /**
     * Kovaryans matrisi: C = (1 / (n - 1)) * Xc^T * Xc, burada Xc ortalaması çıkarılmış veridir.
     * Standartlaştırılmış veri için bu matris korelasyon matrisine eşittir.
     */
    @Timed
    public double[][] covariance(double[][] x) {
        int n = x.length;
        int d = x[0].length;
        double[] means = new double[d];
        for (double[] row : x) {
            for (int j = 0; j < d; j++) {
                means[j] += row[j] / n;
            }
        }
        double[][] cov = new double[d][d];
        for (double[] row : x) {
            for (int a = 0; a < d; a++) {
                double da = row[a] - means[a];
                for (int b = a; b < d; b++) {
                    cov[a][b] += da * (row[b] - means[b]);
                }
            }
        }
        for (int a = 0; a < d; a++) {
            for (int b = a; b < d; b++) {
                cov[a][b] /= (n - 1);
                cov[b][a] = cov[a][b];
            }
        }
        return cov;
    }

    /**
     * Simetrik matrisin özdeğer/özvektör ayrışımı (Apache Commons Math).
     * Sonuç özdeğere göre büyükten küçüğe sıralanır. Özvektörlerin işareti keyfi
     * olduğundan, tekrarlanabilir sonuç için en büyük mutlak bileşeni pozitif yapılır.
     */
    @Timed
    public List<EigenPair> eigenDecomposition(double[][] symmetricMatrix) {
        EigenDecomposition decomposition = new EigenDecomposition(new Array2DRowRealMatrix(symmetricMatrix));
        double[] values = decomposition.getRealEigenvalues();

        List<EigenPair> pairs = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            double[] vector = decomposition.getEigenvector(i).toArray();
            pairs.add(new EigenPair(values[i], normalizeSign(vector)));
        }
        pairs.sort(Comparator.comparingDouble(EigenPair::eigenvalue).reversed());
        return pairs;
    }

    /** İzdüşüm: Z = X * W^T, W satırları seçilen bileşenlerdir (k x d). */
    @Timed
    public double[][] project(double[][] x, double[][] components) {
        double[][] z = new double[x.length][components.length];
        for (int i = 0; i < x.length; i++) {
            for (int k = 0; k < components.length; k++) {
                double sum = 0;
                for (int j = 0; j < x[i].length; j++) {
                    sum += x[i][j] * components[k][j];
                }
                z[i][k] = sum;
            }
        }
        return z;
    }

    /** Geri oluşturma: X' = Z * W (k bileşenden orijinal d boyutlu uzaya). */
    @Timed
    public double[][] reconstruct(double[][] projected, double[][] components) {
        int d = components[0].length;
        double[][] x = new double[projected.length][d];
        for (int i = 0; i < projected.length; i++) {
            for (int k = 0; k < components.length; k++) {
                for (int j = 0; j < d; j++) {
                    x[i][j] += projected[i][k] * components[k][j];
                }
            }
        }
        return x;
    }

    private static double[] normalizeSign(double[] v) {
        int maxIdx = 0;
        for (int i = 1; i < v.length; i++) {
            if (Math.abs(v[i]) > Math.abs(v[maxIdx])) {
                maxIdx = i;
            }
        }
        if (v[maxIdx] < 0) {
            for (int i = 0; i < v.length; i++) {
                v[i] = -v[i];
            }
        }
        return v;
    }
}
```

---

## 21. PcaService.java

**PCA analizi** — `src/main/java/org/example/service/PcaService.java`

```java
package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.model.EigenPair;
import org.example.model.PcaResult;
import org.example.model.PreprocessedData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Temel Bileşenler Analizi (PCA).
 * <pre>
 * 1. Standartlaştırılmış veri X (n x d)
 * 2. Kovaryans matrisi C = X^T X / (n - 1)          (d x d)
 * 3. Özdeğer ayrışımı C v = λ v, λ'lar büyükten küçüğe
 * 4. Açıklanan varyans oranı = λ_i / Σ λ
 * 5. İlk k özvektör ile izdüşüm Z = X W^T           (n x k)
 * 6. Geri oluşturma hatası MSE = mean((X - Z W)^2)
 * </pre>
 */
@Service
public class PcaService {

    private static final Logger log = LoggerFactory.getLogger(PcaService.class);

    private final LinearAlgebraService linearAlgebra;

    public PcaService(LinearAlgebraService linearAlgebra) {
        this.linearAlgebra = linearAlgebra;
    }

    @LogStep("PCA analizi uygulanıyor")
    @Timed
    @ValidateData
    public PcaResult fit(PreprocessedData data, int nComponents) {
        double[][] x = data.standardized();

        double[][] covariance = linearAlgebra.covariance(x);
        List<EigenPair> pairs = linearAlgebra.eigenDecomposition(covariance);

        int d = pairs.size();
        double[] eigenvalues = new double[d];
        double total = 0;
        for (int i = 0; i < d; i++) {
            eigenvalues[i] = pairs.get(i).eigenvalue();
            total += eigenvalues[i];
        }

        double[] ratio = new double[d];
        double[] cumulative = new double[d];
        for (int i = 0; i < d; i++) {
            ratio[i] = eigenvalues[i] / total;
            cumulative[i] = ratio[i] + (i > 0 ? cumulative[i - 1] : 0);
            log.debug("PC{}: özdeğer={}, oran={}", i + 1,
                    String.format("%.4f", eigenvalues[i]), String.format("%.4f", ratio[i]));
        }

        double[][] components = new double[nComponents][];
        for (int k = 0; k < nComponents; k++) {
            components[k] = pairs.get(k).eigenvector();
        }

        double[][] projected = linearAlgebra.project(x, components);
        double[][] reconstructed = linearAlgebra.reconstruct(projected, components);
        double mse = meanSquaredError(x, reconstructed);

        log.info("{} bileşen toplam varyansın %{} kadarını açıklıyor (geri oluşturma MSE = {})",
                nComponents, String.format("%.2f", cumulative[nComponents - 1] * 100), String.format("%.4f", mse));

        return new PcaResult(covariance, eigenvalues, components, ratio, cumulative,
                projected, mse, data.labels(), data.featureNames());
    }

    private static double meanSquaredError(double[][] a, double[][] b) {
        double sum = 0;
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[i].length; j++) {
                double diff = a[i][j] - b[i][j];
                sum += diff * diff;
                count++;
            }
        }
        return sum / count;
    }
}
```

---

## 22. ChartService.java

**Görselleştirme** — `src/main/java/org/example/service/ChartService.java`

```java
package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.exception.AppException;
import org.example.metrics.MethodMetrics;
import org.example.model.PcaResult;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.CategorySeries;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.internal.chartpart.Chart;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.markers.SeriesMarkers;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.IntStream;

/** PCA sonuçlarını ve performans metriklerini PNG grafik olarak kaydeder (XChart). */
@Service
public class ChartService {

    private static final int WIDTH = 1000;
    private static final int HEIGHT = 700;

    @LogStep("Sonuçlar görselleştiriliyor")
    @Timed(warnThresholdMs = 3000)
    public List<Path> createPcaCharts(PcaResult result, Path outputDir) {
        List<Path> files = new ArrayList<>();
        files.add(save(scatterChart(result), outputDir, "pca_scatter"));
        files.add(save(explainedVarianceChart(result), outputDir, "pca_explained_variance"));
        files.add(save(loadingsChart(result), outputDir, "pca_loadings"));
        return files;
    }

    @LogStep("Performans grafiği oluşturuluyor")
    @Timed(warnThresholdMs = 3000)
    public Path createPerformanceChart(Collection<MethodMetrics> metrics, Path outputDir) {
        return save(performanceChart(metrics), outputDir, "performance_metrics");
    }

    /** Metod başına ortalama süre çubuk grafiği. */
    public CategoryChart performanceChart(Collection<MethodMetrics> metrics) {
        List<MethodMetrics> sorted = metrics.stream()
                .sorted((a, b) -> Double.compare(b.averageMillis(), a.averageMillis()))
                .toList();

        CategoryChart chart = new CategoryChartBuilder().width(WIDTH + 200).height(HEIGHT)
                .title("AOP ile Ölçülen Ortalama Metod Süreleri")
                .xAxisTitle("Metod").yAxisTitle("Ortalama süre (ms)").build();
        chart.getStyler().setLegendVisible(false);
        chart.getStyler().setXAxisLabelRotation(35);
        chart.getStyler().setYAxisDecimalPattern("#0.#");
        chart.addSeries("Ortalama süre (ms)",
                sorted.stream().map(MethodMetrics::methodName).toList(),
                sorted.stream().map(MethodMetrics::averageMillis).toList());
        return chart;
    }

    /** PC1 - PC2 düzleminde türlere göre renklendirilmiş saçılım grafiği. */
    public XYChart scatterChart(PcaResult r) {
        XYChart chart = new XYChartBuilder().width(WIDTH).height(HEIGHT)
                .title(String.format("Iris PCA - PC1 (%%%.1f) / PC2 (%%%.1f)",
                        r.explainedVarianceRatio()[0] * 100,
                        r.explainedVarianceRatio().length > 1 ? r.explainedVarianceRatio()[1] * 100 : 0))
                .xAxisTitle("PC1").yAxisTitle("PC2").build();
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setMarkerSize(9);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);

        for (String species : new LinkedHashSet<>(r.labels())) {
            int[] idx = IntStream.range(0, r.labels().size())
                    .filter(i -> r.labels().get(i).equals(species)).toArray();
            double[] xs = new double[idx.length];
            double[] ys = new double[idx.length];
            for (int i = 0; i < idx.length; i++) {
                xs[i] = r.projected()[idx[i]][0];
                ys[i] = r.componentCount() > 1 ? r.projected()[idx[i]][1] : 0;
            }
            chart.addSeries(species, xs, ys).setMarker(SeriesMarkers.CIRCLE);
        }
        return chart;
    }

    /** Scree grafiği: bileşen başına açıklanan varyans (çubuk) ve kümülatif oran (çizgi). */
    public CategoryChart explainedVarianceChart(PcaResult r) {
        List<String> names = IntStream.rangeClosed(1, r.eigenvalues().length).mapToObj(i -> "PC" + i).toList();
        List<Double> ratio = new ArrayList<>();
        List<Double> cumulative = new ArrayList<>();
        for (int i = 0; i < r.eigenvalues().length; i++) {
            ratio.add(r.explainedVarianceRatio()[i] * 100);
            cumulative.add(r.cumulativeVarianceRatio()[i] * 100);
        }

        CategoryChart chart = new CategoryChartBuilder().width(WIDTH).height(HEIGHT)
                .title("Açıklanan Varyans Oranı (Scree Plot)")
                .xAxisTitle("Temel bileşen").yAxisTitle("Varyans (%)").build();
        chart.getStyler().setOverlapped(true);
        chart.getStyler().setYAxisMin(0.0);
        chart.getStyler().setYAxisMax(100.0);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        chart.addSeries("Bileşen başına (%)", names, ratio);
        CategorySeries line = chart.addSeries("Kümülatif (%)", names, cumulative);
        line.setChartCategorySeriesRenderStyle(CategorySeries.CategorySeriesRenderStyle.Line);
        line.setMarker(SeriesMarkers.CIRCLE);
        return chart;
    }

    /** Her özelliğin seçilen bileşenlere katkısı (yüklemeler / loadings). */
    public CategoryChart loadingsChart(PcaResult r) {
        CategoryChart chart = new CategoryChartBuilder().width(WIDTH).height(HEIGHT)
                .title("Bileşen Yüklemeleri (Loadings)")
                .xAxisTitle("Özellik").yAxisTitle("Yükleme").build();
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        chart.getStyler().setYAxisDecimalPattern("#0.00");
        for (int k = 0; k < r.componentCount(); k++) {
            List<Double> values = new ArrayList<>();
            for (double v : r.components()[k]) {
                values.add(v);
            }
            chart.addSeries("PC" + (k + 1), r.featureNames(), values);
        }
        return chart;
    }

    private static Path save(Chart<?, ?> chart, Path dir, String name) {
        try {
            Files.createDirectories(dir);
            Path file = dir.resolve(name + ".png");
            BitmapEncoder.saveBitmap(chart, file.toString(), BitmapEncoder.BitmapFormat.PNG);
            return file;
        } catch (IOException e) {
            throw new AppException("Grafik kaydedilemedi: " + name, e);
        }
    }
}
```

---

## 23. ResultExporter.java

**CSV çıktıları** — `src/main/java/org/example/service/ResultExporter.java`

```java
package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.exception.AppException;
import org.example.model.PcaResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** PCA sonuçlarını CSV dosyalarına yazar (rapor ve ileri analiz için). */
@Service
public class ResultExporter {

    @LogStep("PCA sonuçları CSV olarak kaydediliyor")
    @Timed
    public List<Path> export(PcaResult result, Path outputDir) {
        try {
            Files.createDirectories(outputDir);
            return List.of(writeProjection(result, outputDir.resolve("pca_projection.csv")),
                    writeComponents(result, outputDir.resolve("pca_components.csv")));
        } catch (IOException e) {
            throw new AppException("PCA sonuçları yazılamadı: " + outputDir, e);
        }
    }

    private static Path writeProjection(PcaResult r, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        StringBuilder header = new StringBuilder("species");
        for (int k = 1; k <= r.componentCount(); k++) {
            header.append(",PC").append(k);
        }
        lines.add(header.toString());
        for (int i = 0; i < r.projected().length; i++) {
            StringBuilder sb = new StringBuilder(r.labels().get(i));
            for (double v : r.projected()[i]) {
                sb.append(',').append(String.format(Locale.ROOT, "%.6f", v));
            }
            lines.add(sb.toString());
        }
        return Files.write(file, lines, StandardCharsets.UTF_8);
    }

    private static Path writeComponents(PcaResult r, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("component,eigenvalue,explained_ratio,cumulative_ratio," + String.join(",", r.featureNames()));
        for (int k = 0; k < r.eigenvalues().length; k++) {
            StringBuilder sb = new StringBuilder(String.format(Locale.ROOT, "PC%d,%.6f,%.6f,%.6f",
                    k + 1, r.eigenvalues()[k], r.explainedVarianceRatio()[k], r.cumulativeVarianceRatio()[k]));
            if (k < r.componentCount()) {
                for (double v : r.components()[k]) {
                    sb.append(',').append(String.format(Locale.ROOT, "%.6f", v));
                }
            }
            lines.add(sb.toString());
        }
        return Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
```

---

## 24. IrisSample.java

**Model** — `src/main/java/org/example/model/IrisSample.java`

```java
package org.example.model;

/**
 * Iris veri setindeki tek bir örneği (satırı) temsil eder.
 * Ölçüler santimetre cinsindendir.
 */
public record IrisSample(double sepalLength,
                         double sepalWidth,
                         double petalLength,
                         double petalWidth,
                         String species) {

    /** Sayısal özellikleri {@link IrisDataset#FEATURE_NAMES} sırasıyla döndürür. */
    public double[] features() {
        return new double[]{sepalLength, sepalWidth, petalLength, petalWidth};
    }
}
```

---

## 25. IrisDataset.java

**Model** — `src/main/java/org/example/model/IrisDataset.java`

```java
package org.example.model;

import java.util.List;

/**
 * Yüklenmiş Iris veri setini tutan değiştirilemez (immutable) model.
 */
public final class IrisDataset {

    public static final List<String> FEATURE_NAMES =
            List.of("sepal_length", "sepal_width", "petal_length", "petal_width");

    private final List<IrisSample> samples;
    private final String source;
    private final int skippedRows;

    public IrisDataset(List<IrisSample> samples, String source, int skippedRows) {
        this.samples = List.copyOf(samples);
        this.source = source;
        this.skippedRows = skippedRows;
    }

    public List<IrisSample> samples() {
        return samples;
    }

    public int size() {
        return samples.size();
    }

    public int featureCount() {
        return FEATURE_NAMES.size();
    }

    public String source() {
        return source;
    }

    public int skippedRows() {
        return skippedRows;
    }

    /** Özellikleri n x d boyutunda bir matris olarak döndürür. */
    public double[][] toMatrix() {
        double[][] matrix = new double[samples.size()][];
        for (int i = 0; i < samples.size(); i++) {
            matrix[i] = samples.get(i).features();
        }
        return matrix;
    }

    public List<String> labels() {
        return samples.stream().map(IrisSample::species).toList();
    }

    @Override
    public String toString() {
        return "IrisDataset[" + samples.size() + " örnek, " + featureCount() + " özellik]";
    }
}
```

---

## 26. FeatureStatistics.java

**Model** — `src/main/java/org/example/model/FeatureStatistics.java`

```java
package org.example.model;

/** Tek bir özelliğin tanımlayıcı istatistikleri. */
public record FeatureStatistics(String name,
                                double min,
                                double max,
                                double mean,
                                double median,
                                double stdDev) {
}
```

---

## 27. DatasetSummary.java

**Model** — `src/main/java/org/example/model/DatasetSummary.java`

```java
package org.example.model;

import java.util.List;
import java.util.Map;

/**
 * Veri setinin neleri kapsadığını özetleyen rapor: boyut, sınıflar,
 * özellik istatistikleri, eksik ve tekrarlanan kayıtlar.
 */
public record DatasetSummary(int rowCount,
                             int featureCount,
                             Map<String, Long> classDistribution,
                             List<FeatureStatistics> featureStatistics,
                             Map<String, List<FeatureStatistics>> statisticsBySpecies,
                             double[][] correlationMatrix,
                             int missingValueCount,
                             int duplicateRowCount,
                             int skippedRowCount) {

    @Override
    public String toString() {
        return "DatasetSummary[" + rowCount + " satır, " + classDistribution.size() + " sınıf]";
    }
}
```

---

## 28. PreprocessedData.java

**Model** — `src/main/java/org/example/model/PreprocessedData.java`

```java
package org.example.model;

import java.util.List;

/**
 * Ön işleme sonrası veri: z-skor ile standartlaştırılmış matris ve
 * geri dönüşüm için kullanılan ortalama / standart sapma değerleri.
 */
public record PreprocessedData(double[][] standardized,
                               double[] means,
                               double[] stdDevs,
                               List<String> labels,
                               List<String> featureNames) {

    public int rows() {
        return standardized.length;
    }

    public int columns() {
        return standardized.length == 0 ? 0 : standardized[0].length;
    }

    @Override
    public String toString() {
        return "PreprocessedData[" + rows() + "x" + columns() + ", standartlaştırılmış]";
    }
}
```

---

## 29. EigenPair.java

**Model** — `src/main/java/org/example/model/EigenPair.java`

```java
package org.example.model;

/** Bir özdeğer ve ona ait birim özvektör. */
public record EigenPair(double eigenvalue, double[] eigenvector) {
}
```

---

## 30. PcaResult.java

**Model** — `src/main/java/org/example/model/PcaResult.java`

```java
package org.example.model;

import java.util.List;

/**
 * PCA analizinin tüm çıktıları.
 *
 * @param covarianceMatrix        standartlaştırılmış verinin kovaryans (= korelasyon) matrisi
 * @param eigenvalues             büyükten küçüğe sıralanmış tüm özdeğerler
 * @param components              seçilen bileşenler; components[k], k. temel bileşenin özvektörü (yüklemeleri)
 * @param explainedVarianceRatio  her bileşenin açıkladığı varyans oranı (tüm bileşenler)
 * @param cumulativeVarianceRatio kümülatif açıklanan varyans oranı
 * @param projected               verinin seçilen bileşenlere izdüşümü (n x k)
 * @param reconstructionError     k bileşenle geri oluşturmadaki ortalama kare hata (MSE)
 */
public record PcaResult(double[][] covarianceMatrix,
                        double[] eigenvalues,
                        double[][] components,
                        double[] explainedVarianceRatio,
                        double[] cumulativeVarianceRatio,
                        double[][] projected,
                        double reconstructionError,
                        List<String> labels,
                        List<String> featureNames) {

    public int componentCount() {
        return components.length;
    }

    @Override
    public String toString() {
        return "PcaResult[" + componentCount() + " bileşen, açıklanan varyans="
                + String.format("%%%.2f", cumulativeVarianceRatio[componentCount() - 1] * 100) + "]";
    }
}
```

---

## 31. AppException.java

**Hata sınıfı** — `src/main/java/org/example/exception/AppException.java`

```java
package org.example.exception;

/**
 * Uygulamadaki tüm alan (domain) hatalarının temel sınıfı.
 * {@code handled} bayrağı, hatanın AOP hata yönetimi katmanında bir kez
 * loglandığını işaretler; böylece iç içe çağrılarda aynı hata tekrar tekrar loglanmaz.
 */
public class AppException extends RuntimeException {

    private boolean handled;

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }

    public boolean isHandled() {
        return handled;
    }

    public void markHandled() {
        this.handled = true;
    }
}
```

---

## 32. DataLoadException.java

**Hata sınıfı** — `src/main/java/org/example/exception/DataLoadException.java`

```java
package org.example.exception;

/** Veri seti okunamadığında fırlatılır. */
public class DataLoadException extends AppException {

    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

---

## 33. DataValidationException.java

**Hata sınıfı** — `src/main/java/org/example/exception/DataValidationException.java`

```java
package org.example.exception;

import java.util.List;

/** Veri doğrulama kurallarından biri ihlal edildiğinde fırlatılır. */
public class DataValidationException extends AppException {

    private final List<String> violations;

    public DataValidationException(String context, List<String> violations) {
        super(context + " doğrulaması başarısız: " + String.join("; ", violations));
        this.violations = List.copyOf(violations);
    }

    public List<String> violations() {
        return violations;
    }
}
```

---

## 34. PcaComputationException.java

**Hata sınıfı** — `src/main/java/org/example/exception/PcaComputationException.java`

```java
package org.example.exception;

/** PCA hesaplaması sırasında oluşan beklenmeyen çalışma zamanı hataları için sarmalayıcı. */
public class PcaComputationException extends AppException {

    public PcaComputationException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

---

## 35. ErrorScenarioRunner.java

**Hata senaryoları** — `src/main/java/org/example/demo/ErrorScenarioRunner.java`

```java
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
```

---

## 36. Stats.java

**Yardımcı: istatistik** — `src/main/java/org/example/support/Stats.java`

```java
package org.example.support;

import java.util.Arrays;

/** Basit istatistik yardımcıları. */
public final class Stats {

    private Stats() {
    }

    public static double[] column(double[][] matrix, int j) {
        double[] col = new double[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            col[i] = matrix[i][j];
        }
        return col;
    }

    public static double[] nonMissing(double[] values) {
        return Arrays.stream(values).filter(v -> !Double.isNaN(v)).toArray();
    }

    public static double mean(double[] values) {
        return Arrays.stream(values).average().orElse(Double.NaN);
    }

    public static double median(double[] values) {
        if (values.length == 0) {
            return Double.NaN;
        }
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int mid = sorted.length / 2;
        return sorted.length % 2 == 0 ? (sorted[mid - 1] + sorted[mid]) / 2.0 : sorted[mid];
    }

    /** Örneklem standart sapması (n - 1 ile). */
    public static double sampleStdDev(double[] values) {
        if (values.length < 2) {
            return Double.NaN;
        }
        double m = mean(values);
        double ss = 0;
        for (double v : values) {
            ss += (v - m) * (v - m);
        }
        return Math.sqrt(ss / (values.length - 1));
    }

    public static double pearson(double[] x, double[] y) {
        double mx = mean(x);
        double my = mean(y);
        double sxy = 0;
        double sxx = 0;
        double syy = 0;
        for (int i = 0; i < x.length; i++) {
            sxy += (x[i] - mx) * (y[i] - my);
            sxx += (x[i] - mx) * (x[i] - mx);
            syy += (y[i] - my) * (y[i] - my);
        }
        return sxy / Math.sqrt(sxx * syy);
    }
}
```

---

## 37. ArgFormatter.java

**Yardımcı: log biçimlendirme** — `src/main/java/org/example/support/ArgFormatter.java`

```java
package org.example.support;

import org.aspectj.lang.JoinPoint;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/** Log mesajlarında argüman ve dönüş değerlerini kısa, okunabilir biçimde gösterir. */
public final class ArgFormatter {

    private static final int MAX_LENGTH = 80;

    private ArgFormatter() {
    }

    /** "SinifAdi.metodAdi" biçiminde kısa imza. */
    public static String shortSignature(JoinPoint jp) {
        return jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName();
    }

    public static String args(Object[] args) {
        return Arrays.stream(args).map(ArgFormatter::value).collect(Collectors.joining(", "));
    }

    public static String value(Object o) {
        String text = switch (o) {
            case null -> "null";
            case double[][] m -> "double[" + m.length + "][" + (m.length == 0 ? 0 : m[0].length) + "]";
            case double[] a -> "double[" + a.length + "]";
            case Collection<?> c -> c.getClass().getSimpleName() + "(size=" + c.size() + ")";
            case Map<?, ?> m -> "Map(size=" + m.size() + ")";
            case String s -> "\"" + s + "\"";
            default -> o.toString();
        };
        return text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) + "..." : text;
    }
}
```

---

## 38. ConsoleReportPrinter.java

**Yardımcı: konsol raporu** — `src/main/java/org/example/support/ConsoleReportPrinter.java`

```java
package org.example.support;

import org.example.model.DatasetSummary;
import org.example.model.FeatureStatistics;
import org.example.model.PcaResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Veri seti özetini ve PCA sonuçlarını konsola tablo halinde yazar. */
@Component
public class ConsoleReportPrinter {

    private static final String LINE = "=".repeat(78);

    public void printDatasetSummary(DatasetSummary s) {
        StringBuilder sb = new StringBuilder();
        sb.append('\n').append(LINE).append('\n');
        sb.append("IRIS VERİ SETİ - KAPSAM VE İSTATİSTİKLER\n").append(LINE).append('\n');
        sb.append(String.format("Örnek (satır) sayısı : %d%n", s.rowCount()));
        sb.append(String.format("Özellik sayısı       : %d (sepal_length, sepal_width, petal_length, petal_width - cm)%n",
                s.featureCount()));
        sb.append(String.format("Hedef değişken       : species (%d sınıf)%n", s.classDistribution().size()));
        s.classDistribution().forEach((k, v) ->
                sb.append(String.format("    %-12s : %d örnek (%%%.1f)%n", k, v, 100.0 * v / s.rowCount())));
        sb.append(String.format("Eksik değer          : %d%n", s.missingValueCount()));
        sb.append(String.format("Tekrarlanan satır    : %d%n", s.duplicateRowCount()));
        sb.append(String.format("Atlanan bozuk satır  : %d%n%n", s.skippedRowCount()));

        sb.append("Genel tanımlayıcı istatistikler:\n");
        appendStatsTable(sb, s.featureStatistics());

        for (Map.Entry<String, List<FeatureStatistics>> e : s.statisticsBySpecies().entrySet()) {
            sb.append("\nTür: ").append(e.getKey()).append('\n');
            appendStatsTable(sb, e.getValue());
        }

        sb.append("\nKorelasyon matrisi (Pearson):\n");
        appendMatrix(sb, s.correlationMatrix(), s.featureStatistics().stream().map(FeatureStatistics::name).toList());
        System.out.println(sb);
    }

    public void printPcaResult(PcaResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append('\n').append(LINE).append('\n');
        sb.append("PCA SONUÇLARI\n").append(LINE).append('\n');
        sb.append("Kovaryans matrisi (standartlaştırılmış veri):\n");
        appendMatrix(sb, r.covarianceMatrix(), r.featureNames());

        sb.append(String.format("%n%-6s %12s %16s %14s%n", "Bileşen", "Özdeğer", "Açıklanan (%)", "Kümülatif (%)"));
        for (int i = 0; i < r.eigenvalues().length; i++) {
            sb.append(String.format(Locale.ROOT, "PC%-5d %12.4f %16.2f %14.2f%n", i + 1, r.eigenvalues()[i],
                    r.explainedVarianceRatio()[i] * 100, r.cumulativeVarianceRatio()[i] * 100));
        }

        sb.append("\nBileşen yüklemeleri (özvektörler):\n");
        sb.append(String.format("%-14s", ""));
        for (int k = 0; k < r.componentCount(); k++) {
            sb.append(String.format("%10s", "PC" + (k + 1)));
        }
        sb.append('\n');
        for (int j = 0; j < r.featureNames().size(); j++) {
            sb.append(String.format("%-14s", r.featureNames().get(j)));
            for (int k = 0; k < r.componentCount(); k++) {
                sb.append(String.format(Locale.ROOT, "%10.4f", r.components()[k][j]));
            }
            sb.append('\n');
        }

        sb.append(String.format(Locale.ROOT, "%nSeçilen bileşen sayısı: %d -> toplam varyansın %%%.2f'si korunuyor%n",
                r.componentCount(), r.cumulativeVarianceRatio()[r.componentCount() - 1] * 100));
        sb.append(String.format(Locale.ROOT, "Geri oluşturma hatası (MSE): %.6f%n", r.reconstructionError()));
        sb.append("\nİlk 5 örneğin izdüşümü:\n");
        for (int i = 0; i < Math.min(5, r.projected().length); i++) {
            sb.append(String.format("  %-12s", r.labels().get(i)));
            for (double v : r.projected()[i]) {
                sb.append(String.format(Locale.ROOT, "%10.4f", v));
            }
            sb.append('\n');
        }
        System.out.println(sb);
    }

    private static void appendStatsTable(StringBuilder sb, List<FeatureStatistics> stats) {
        sb.append(String.format("  %-14s %8s %8s %8s %8s %8s%n", "Özellik", "Min", "Maks", "Ort.", "Medyan", "Std"));
        for (FeatureStatistics f : stats) {
            sb.append(String.format(Locale.ROOT, "  %-14s %8.3f %8.3f %8.3f %8.3f %8.3f%n",
                    f.name(), f.min(), f.max(), f.mean(), f.median(), f.stdDev()));
        }
    }

    private static void appendMatrix(StringBuilder sb, double[][] m, List<String> names) {
        sb.append(String.format("  %-14s", ""));
        names.forEach(n -> sb.append(String.format("%14s", n)));
        sb.append('\n');
        for (int i = 0; i < m.length; i++) {
            sb.append(String.format("  %-14s", names.get(i)));
            for (double v : m[i]) {
                sb.append(String.format(Locale.ROOT, "%14.4f", v));
            }
            sb.append('\n');
        }
    }
}
```

---

## 39. ResultsWindow.java

**Masaüstü arayüzü** — `src/main/java/org/example/ui/ResultsWindow.java`

```java
package org.example.ui;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.metrics.MethodMetrics;
import org.example.metrics.PerformanceMonitor;
import org.example.model.DatasetSummary;
import org.example.model.FeatureStatistics;
import org.example.model.PcaResult;
import org.example.pipeline.AnalysisOutcome;
import org.example.service.ChartService;
import org.knowm.xchart.XChartPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Analizin tüm çıktılarını tek pencerede toplayan masaüstü arayüzü:
 * veri seti özeti, PCA sonuçları, grafikler, AOP performans metrikleri ve log dosyaları.
 * <p>
 * Arayüz yalnızca hazır sonuçları gösterir; hesaplama ve AOP izleme işini yapmaz.
 */
public class ResultsWindow extends JFrame {

    private static final Color CARD_BORDER = new Color(0xD9DDE3);
    private static final Color MUTED = new Color(0x6B7280);
    private static final Color ERROR_COLOR = new Color(0xC62828);
    private static final Color WARN_COLOR = new Color(0xB26A00);
    private static final Color DEBUG_COLOR = new Color(0x8A8F98);
    private static final Pattern LOG_LINE_START = Pattern.compile("^\\d{4}-\\d{2}-\\d{2} .*");
    private static final List<String> LOG_FILES = List.of("application.log", "errors.log", "performance.log");

    private final Path outputDir;
    private final Path logDir;

    public ResultsWindow(AnalysisOutcome outcome, PerformanceMonitor monitor, ChartService charts,
                         Path outputDir, Path logDir) {
        super("Iris PCA + AOP - Sonuçlar");
        this.outputDir = outputDir;
        this.logDir = logDir;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Veri Seti", datasetTab(outcome.summary()));
        tabs.addTab("PCA Sonuçları", pcaTab(outcome.pcaResult()));
        tabs.addTab("Grafikler", chartsTab(outcome.pcaResult(), charts));
        tabs.addTab("AOP Performans", performanceTab(monitor, charts));
        tabs.addTab("Loglar", logsTab());

        JPanel root = new JPanel(new BorderLayout());
        root.add(tabs, BorderLayout.CENTER);
        root.add(statusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 840);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
    }

    /** Temayı ayarlar, pencereyi oluşturur ve gösterir. Swing (EDT) thread'inde çağrılmalıdır. */
    public static ResultsWindow open(AnalysisOutcome outcome, PerformanceMonitor monitor, ChartService charts,
                                     Path outputDir, Path logDir) {
        FlatLightLaf.setup();
        UIManager.put("TabbedPane.showTabSeparators", true);
        ResultsWindow window = new ResultsWindow(outcome, monitor, charts, outputDir, logDir);
        window.setVisible(true);
        return window;
    }

    // ------------------------------------------------------------------ Veri Seti

    private JComponent datasetTab(DatasetSummary s) {
        JPanel cards = cardRow(
                card("Örnek sayısı", String.valueOf(s.rowCount())),
                card("Özellik sayısı", String.valueOf(s.featureCount())),
                card("Sınıf sayısı", String.valueOf(s.classDistribution().size())),
                card("Eksik değer", String.valueOf(s.missingValueCount())),
                card("Tekrarlanan satır", String.valueOf(s.duplicateRowCount())),
                card("Atlanan bozuk satır", String.valueOf(s.skippedRowCount())));

        List<Object[]> classRows = new ArrayList<>();
        s.classDistribution().forEach((k, v) ->
                classRows.add(new Object[]{k, v.intValue(), 100.0 * v / s.rowCount()}));
        JTable classTable = table(new String[]{"Tür", "Örnek", "Oran (%)"}, classRows, 1);

        // Genel ve tür bazında istatistikler arasında geçiş
        JComboBox<String> scope = new JComboBox<>();
        scope.addItem("Tüm veri");
        s.statisticsBySpecies().keySet().forEach(scope::addItem);
        JTable statsTable = table(statsColumns(), statsRows(s.featureStatistics()), 3);
        scope.addActionListener(e -> {
            List<FeatureStatistics> stats = scope.getSelectedIndex() == 0
                    ? s.featureStatistics()
                    : s.statisticsBySpecies().get((String) scope.getSelectedItem());
            statsTable.setModel(model(statsColumns(), statsRows(stats)));
        });
        JPanel statsHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statsHeader.add(new JLabel("Kapsam:"));
        statsHeader.add(scope);

        List<String> names = s.featureStatistics().stream().map(FeatureStatistics::name).toList();
        JTable corrTable = matrixTable(s.correlationMatrix(), names);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.add(section("Sınıf dağılımı", scroll(classTable, 120)), BorderLayout.NORTH);
        left.add(section("Tanımlayıcı istatistikler (cm)", withHeader(statsHeader, scroll(statsTable, 160))),
                BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.add(section("Korelasyon matrisi (Pearson)", scroll(corrTable, 150)), BorderLayout.NORTH);
        right.add(note("<html>Kırmızı: güçlü pozitif ilişki, mavi: negatif ilişki.<br>"
                + "petal_length ile petal_width arasındaki 0.96'lık korelasyon, verinin daha az boyutla "
                + "ifade edilebileceğini gösterir. PCA bu bilgiyi kullanır.</html>"), BorderLayout.CENTER);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.add(left);
        body.add(right);
        return page(cards, body);
    }

    private static String[] statsColumns() {
        return new String[]{"Özellik", "Min", "Maks", "Ortalama", "Medyan", "Std. sapma"};
    }

    private static List<Object[]> statsRows(List<FeatureStatistics> stats) {
        return stats.stream()
                .map(f -> new Object[]{f.name(), f.min(), f.max(), f.mean(), f.median(), f.stdDev()})
                .toList();
    }

    // ------------------------------------------------------------------ PCA

    private JComponent pcaTab(PcaResult r) {
        int k = r.componentCount();
        JPanel cards = cardRow(
                card("Seçilen bileşen", String.valueOf(k)),
                card("Korunan varyans", String.format(Locale.ROOT, "%%%.2f", r.cumulativeVarianceRatio()[k - 1] * 100)),
                card("PC1 açıklanan", String.format(Locale.ROOT, "%%%.2f", r.explainedVarianceRatio()[0] * 100)),
                card("Geri oluşturma MSE", String.format(Locale.ROOT, "%.4f", r.reconstructionError())));

        List<Object[]> eigenRows = new ArrayList<>();
        for (int i = 0; i < r.eigenvalues().length; i++) {
            eigenRows.add(new Object[]{"PC" + (i + 1), r.eigenvalues()[i],
                    r.explainedVarianceRatio()[i] * 100, r.cumulativeVarianceRatio()[i] * 100,
                    i < k ? "Seçildi" : "-"});
        }
        JTable eigenTable = table(new String[]{"Bileşen", "Özdeğer", "Açıklanan (%)", "Kümülatif (%)", "Durum"},
                eigenRows, 4);

        String[] loadCols = new String[k + 1];
        loadCols[0] = "Özellik";
        for (int c = 0; c < k; c++) {
            loadCols[c + 1] = "PC" + (c + 1);
        }
        List<Object[]> loadRows = new ArrayList<>();
        for (int j = 0; j < r.featureNames().size(); j++) {
            Object[] row = new Object[k + 1];
            row[0] = r.featureNames().get(j);
            for (int c = 0; c < k; c++) {
                row[c + 1] = r.components()[c][j];
            }
            loadRows.add(row);
        }
        JTable loadTable = table(loadCols, loadRows, 4);

        List<Object[]> projRows = new ArrayList<>();
        for (int i = 0; i < r.projected().length; i++) {
            Object[] row = new Object[k + 2];
            row[0] = i + 1;
            row[1] = r.labels().get(i);
            for (int c = 0; c < k; c++) {
                row[c + 2] = r.projected()[i][c];
            }
            projRows.add(row);
        }
        String[] projCols = new String[k + 2];
        projCols[0] = "#";
        projCols[1] = "Tür";
        System.arraycopy(loadCols, 1, projCols, 2, k);
        JTable projTable = table(projCols, projRows, 4);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.add(section("Özdeğerler ve açıklanan varyans", scroll(eigenTable, 140)), BorderLayout.NORTH);
        left.add(section("Bileşen yüklemeleri (özvektörler)", scroll(loadTable, 130)), BorderLayout.CENTER);
        left.add(note("<html><body style='width:540px'>PC1 çiçeğin genel büyüklüğünü (özellikle taç yaprak ölçülerini), "
                + "PC2 ise büyük ölçüde çanak yaprak genişliğini (sepal_width) temsil eder.</html>"),
                BorderLayout.SOUTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.add(left);
        body.add(section("İzdüşüm: 150 örneğin yeni koordinatları (sütun başlığına tıklayarak sıralayın)",
                scroll(projTable, 300)));
        return page(cards, body);
    }

    // ------------------------------------------------------------------ Grafikler

    private JComponent chartsTab(PcaResult r, ChartService charts) {
        JTabbedPane inner = new JTabbedPane(JTabbedPane.LEFT);
        inner.addTab("PC1 - PC2 saçılım", new XChartPanel<>(charts.scatterChart(r)));
        inner.addTab("Açıklanan varyans", new XChartPanel<>(charts.explainedVarianceChart(r)));
        inner.addTab("Bileşen yüklemeleri", new XChartPanel<>(charts.loadingsChart(r)));
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(inner, BorderLayout.CENTER);
        p.add(note("Grafiğe sağ tıklayarak PNG/JPG olarak kaydedebilirsiniz. "
                + "Aynı grafikler output/ klasörüne de kaydedildi."), BorderLayout.SOUTH);
        return p;
    }

    // ------------------------------------------------------------------ Performans

    private JComponent performanceTab(PerformanceMonitor monitor, ChartService charts) {
        Collection<MethodMetrics> metrics = monitor.snapshot();
        long calls = metrics.stream().mapToLong(MethodMetrics::callCount).sum();
        long failures = metrics.stream().mapToLong(MethodMetrics::failureCount).sum();
        Map<String, Long> errors = monitor.errorCounts();

        JPanel cards = cardRow(
                card("Ölçülen çağrı (@Timed)", String.valueOf(calls)),
                card("Başarısız çağrı", String.valueOf(failures)),
                card("Doğrulama kontrolü", String.valueOf(monitor.validationChecks())),
                card("Başarısız doğrulama", String.valueOf(monitor.validationFailures())),
                card("Yakalanan hata", String.valueOf(errors.values().stream().mapToLong(Long::longValue).sum())));

        List<Object[]> rows = metrics.stream()
                .sorted(Comparator.comparingLong(MethodMetrics::totalNanos).reversed())
                .map(m -> new Object[]{m.methodName(), (int) m.callCount(), (int) m.failureCount(),
                        m.successRate(), m.averageMillis(), m.minMillis(), m.maxMillis(), m.totalMillis(),
                        m.cpuMillis(), m.allocatedKb()})
                .toList();
        JTable table = table(new String[]{"Metod", "Çağrı", "Hata", "Başarı (%)", "Ort. (ms)", "Min (ms)",
                "Maks (ms)", "Toplam (ms)", "CPU (ms)", "Bellek (KB)"}, rows, 3);
        table.getColumnModel().getColumn(0).setPreferredWidth(300);

        List<Object[]> errorRows = new ArrayList<>();
        errors.forEach((type, count) -> errorRows.add(new Object[]{type, count.intValue()}));
        JTable errorTable = table(new String[]{"Hata türü", "Adet"}, errorRows, 0);

        JPanel top = new JPanel(new BorderLayout(16, 0));
        top.add(section("Metod bazında ölçümler (PerformanceAspect)", scroll(table, 190)), BorderLayout.CENTER);
        JPanel errorPanel = section("Hata dağılımı (ExceptionHandlingAspect)", scroll(errorTable, 120));
        errorPanel.setPreferredSize(new Dimension(320, 0));
        top.add(errorPanel, BorderLayout.EAST);

        XChartPanel<?> chart = new XChartPanel<>(charts.performanceChart(metrics));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, chart);
        split.setResizeWeight(0.35);
        split.setBorder(null);

        JPanel body = new JPanel(new BorderLayout(0, 6));
        body.add(split, BorderLayout.CENTER);
        body.add(note("İç içe çağrılarda dış metodun süresi iç metodların süresini de kapsar "
                + "(ör. IrisPcaPipeline.run tüm adımları içerir)."), BorderLayout.SOUTH);
        return page(cards, body);
    }

    // ------------------------------------------------------------------ Loglar

    private JComponent logsTab() {
        JComboBox<String> file = new JComboBox<>(LOG_FILES.toArray(String[]::new));
        JComboBox<String> level = new JComboBox<>(new String[]{"TÜMÜ", "ERROR", "WARN", "INFO", "DEBUG"});
        JTextField search = new JTextField(22);
        search.putClientProperty("JTextField.placeholderText", "Ara (ör. PcaService, ADIM, Doğrulama)");
        JButton refresh = new JButton("Yenile");
        JLabel info = new JLabel(" ");
        info.setForeground(MUTED);

        JTextPane text = new JTextPane();
        text.setEditable(false);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        Runnable reload = () -> {
            int shown = renderLog(text, logDir.resolve((String) file.getSelectedItem()),
                    (String) level.getSelectedItem(), search.getText().trim());
            info.setText(shown + " satır  |  " + logDir.resolve((String) file.getSelectedItem()).toAbsolutePath());
        };
        file.addActionListener(e -> reload.run());
        level.addActionListener(e -> reload.run());
        search.addActionListener(e -> reload.run());
        refresh.addActionListener(e -> reload.run());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.add(new JLabel("Dosya:"));
        toolbar.add(file);
        toolbar.add(new JLabel("Seviye:"));
        toolbar.add(level);
        toolbar.add(search);
        toolbar.add(refresh);
        toolbar.add(info);

        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        p.add(toolbar, BorderLayout.NORTH);
        p.add(new JScrollPane(text), BorderLayout.CENTER);
        reload.run();
        return p;
    }

    /** Log dosyasını seviye ve metin filtresiyle, seviyeye göre renklendirerek gösterir. */
    private static int renderLog(JTextPane pane, Path file, String level, String query) {
        List<String> lines;
        try {
            lines = Files.exists(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : List.of("(dosya henüz oluşmadı)");
        } catch (IOException e) {
            lines = List.of("Log dosyası okunamadı: " + e.getMessage());
        }

        StyledDocument doc = pane.getStyledDocument();
        int shown = 0;
        try {
            doc.remove(0, doc.getLength());
            boolean keep = false;
            String lower = query.toLowerCase(Locale.ROOT);
            Color current = Color.BLACK;
            for (String line : lines) {
                if (LOG_LINE_START.matcher(line).matches()) {
                    boolean levelOk = "TÜMÜ".equals(level) || line.contains(" " + level + " ");
                    boolean textOk = lower.isEmpty() || line.toLowerCase(Locale.ROOT).contains(lower);
                    keep = levelOk && textOk;
                    current = line.contains(" ERROR ") ? ERROR_COLOR
                            : line.contains(" WARN ") ? WARN_COLOR
                            : line.contains(" DEBUG ") ? DEBUG_COLOR : Color.BLACK;
                }
                // Stack trace gibi devam satırları, ait olduğu log kaydıyla birlikte gösterilir
                if (keep) {
                    SimpleAttributeSet style = new SimpleAttributeSet();
                    StyleConstants.setForeground(style, current);
                    StyleConstants.setBold(style, current == ERROR_COLOR);
                    doc.insertString(doc.getLength(), line + "\n", style);
                    shown++;
                }
            }
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        pane.setCaretPosition(0);
        return shown;
    }

    // ------------------------------------------------------------------ Durum çubuğu

    private JComponent statusBar() {
        JButton openOutput = new JButton("Çıktı klasörünü aç");
        openOutput.addActionListener(e -> openFolder(outputDir));
        JButton openLogs = new JButton("Log klasörünü aç");
        openLogs.addActionListener(e -> openFolder(logDir));

        JLabel label = new JLabel("Çıktılar: " + outputDir.toAbsolutePath() + "   |   Loglar: " + logDir.toAbsolutePath());
        label.setForeground(MUTED);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, CARD_BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        bar.add(label, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(openOutput);
        buttons.add(openLogs);
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    private void openFolder(Path dir) {
        try {
            Files.createDirectories(dir);
            Desktop.getDesktop().open(dir.toAbsolutePath().toFile());
        } catch (IOException | UnsupportedOperationException ex) {
            JOptionPane.showMessageDialog(this, "Klasör açılamadı: " + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ Yardımcılar

    private static JComponent page(JComponent header, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        p.add(header, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private static JPanel cardRow(JComponent... cards) {
        JPanel row = new JPanel(new GridLayout(1, cards.length, 12, 0));
        for (JComponent c : cards) {
            row.add(c);
        }
        return row;
    }

    private static JComponent card(String title, String value) {
        JLabel v = new JLabel(value);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 22f));
        JLabel t = new JLabel(title);
        t.setForeground(MUTED);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(v);
        return p;
    }

    private static JPanel section(String title, JComponent content) {
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.add(label, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private static JComponent withHeader(JComponent header, JComponent content) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.add(header, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private static JLabel note(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        l.setVerticalAlignment(SwingConstants.TOP);
        l.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        return l;
    }

    private static JScrollPane scroll(JTable table, int preferredHeight) {
        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(200, preferredHeight));
        return sp;
    }

    private static DefaultTableModel model(String[] columns, List<Object[]> rows) {
        return new DefaultTableModel(rows.toArray(Object[][]::new), columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                Object v = getRowCount() > 0 ? getValueAt(0, column) : null;
                return v == null ? Object.class : v.getClass();
            }
        };
    }

    /** Salt okunur, sütun başlığına tıklayınca sıralanan tablo. */
    private static JTable table(String[] columns, List<Object[]> rows, int decimals) {
        JTable t = new JTable(model(columns, rows));
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setRowHeight(24);
        t.setDefaultRenderer(Double.class, new DecimalRenderer(decimals));
        return t;
    }

    /** Korelasyon matrisi: değerler -1 (mavi) ile +1 (kırmızı) arasında renklendirilir. */
    private static JTable matrixTable(double[][] m, List<String> names) {
        String[] cols = new String[names.size() + 1];
        cols[0] = "";
        for (int i = 0; i < names.size(); i++) {
            cols[i + 1] = names.get(i);
        }
        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < m.length; i++) {
            Object[] row = new Object[m.length + 1];
            row[0] = names.get(i);
            for (int j = 0; j < m.length; j++) {
                row[j + 1] = m[i][j];
            }
            rows.add(row);
        }
        JTable t = new JTable(model(cols, rows));
        t.setRowHeight(28);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Double.class, new HeatmapRenderer());
        return t;
    }

    private static class DecimalRenderer extends DefaultTableCellRenderer {
        private final String format;

        DecimalRenderer(int decimals) {
            this.format = "%." + decimals + "f";
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            setText(value instanceof Double d ? String.format(Locale.ROOT, format, d) : String.valueOf(value));
        }
    }

    private static class HeatmapRenderer extends DecimalRenderer {
        HeatmapRenderer() {
            super(3);
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            double v = value instanceof Double d ? Math.max(-1, Math.min(1, d)) : 0;
            Color base = v >= 0 ? new Color(0xE53935) : new Color(0x1E88E5);
            double a = Math.abs(v);
            c.setBackground(new Color(
                    (int) (255 + (base.getRed() - 255) * a * 0.85),
                    (int) (255 + (base.getGreen() - 255) * a * 0.85),
                    (int) (255 + (base.getBlue() - 255) * a * 0.85)));
            c.setForeground(a > 0.6 ? Color.WHITE : Color.BLACK);
            return c;
        }
    }
}
```

---

## 40. logback.xml

**Log yapılandırması** — `src/main/resources/logback.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!--
  Log yönetimi:
   - Konsol        : INFO ve üzeri, okunabilir kısa format
   - application.log : DEBUG dahil tüm uygulama logları (metod giriş/çıkış izleri)
   - errors.log    : yalnızca WARN ve ERROR (hata analizi için)
   - performance.log : PerformanceAspect ölçümleri ("PERFORMANCE" logger'ı)
  Dosyalar günlük ve boyuta göre döndürülür (rolling), eski dosyalar 7 gün saklanır.
-->
<configuration>

    <property name="LOG_DIR" value="logs"/>
    <property name="FILE_PATTERN"
              value="%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level [%X{step:-main}] %logger{36} - %msg%n"/>

    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <filter class="ch.qos.logback.classic.filter.ThresholdFilter">
            <level>INFO</level>
        </filter>
        <encoder>
            <!-- %nopex: konsolda stack trace gösterilmez, tam iz application.log ve errors.log'dadır -->
            <pattern>%d{HH:mm:ss.SSS} %-5level [%X{step:-main}] %logger{0} - %msg%n%nopex</pattern>
        </encoder>
    </appender>

    <appender name="APP_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_DIR}/application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_DIR}/archive/application.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>5MB</maxFileSize>
            <maxHistory>7</maxHistory>
            <totalSizeCap>50MB</totalSizeCap>
        </rollingPolicy>
        <encoder>
            <charset>UTF-8</charset>
            <pattern>${FILE_PATTERN}</pattern>
        </encoder>
    </appender>

    <appender name="ERROR_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_DIR}/errors.log</file>
        <filter class="ch.qos.logback.classic.filter.ThresholdFilter">
            <level>WARN</level>
        </filter>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_DIR}/archive/errors.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>5MB</maxFileSize>
            <maxHistory>7</maxHistory>
        </rollingPolicy>
        <encoder>
            <charset>UTF-8</charset>
            <pattern>${FILE_PATTERN}</pattern>
        </encoder>
    </appender>

    <appender name="PERF_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_DIR}/performance.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_DIR}/archive/performance.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>5MB</maxFileSize>
            <maxHistory>7</maxHistory>
        </rollingPolicy>
        <encoder>
            <charset>UTF-8</charset>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%X{step:-main}] %msg%n</pattern>
        </encoder>
    </appender>

    <!-- Performans ölçümleri yalnızca performance.log'a gider -->
    <logger name="PERFORMANCE" level="INFO" additivity="false">
        <appender-ref ref="PERF_FILE"/>
    </logger>

    <logger name="org.example" level="DEBUG"/>
    <logger name="org.springframework" level="WARN"/>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="APP_FILE"/>
        <appender-ref ref="ERROR_FILE"/>
    </root>
</configuration>
```

---

## 41. IrisPcaAopTest.java

**Birim testleri** — `src/test/java/org/example/IrisPcaAopTest.java`

```java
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
```

