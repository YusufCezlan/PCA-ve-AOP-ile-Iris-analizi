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
