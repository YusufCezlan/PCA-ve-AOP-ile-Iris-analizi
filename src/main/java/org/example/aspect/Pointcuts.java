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
