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
