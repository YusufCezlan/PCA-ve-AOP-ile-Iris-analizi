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
