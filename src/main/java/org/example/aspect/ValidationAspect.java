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
