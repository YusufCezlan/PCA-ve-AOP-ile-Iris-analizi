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
