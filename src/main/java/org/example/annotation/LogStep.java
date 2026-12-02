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
