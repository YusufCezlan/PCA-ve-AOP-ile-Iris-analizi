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
