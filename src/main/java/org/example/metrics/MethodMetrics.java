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
