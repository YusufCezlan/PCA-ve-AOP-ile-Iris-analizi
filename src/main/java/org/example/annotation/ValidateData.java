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
