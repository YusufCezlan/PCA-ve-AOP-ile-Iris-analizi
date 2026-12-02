package org.example.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring yapılandırması.
 * {@code @EnableAspectJAutoProxy} ile @Aspect sınıfları devreye girer; Spring her servis
 * bean'i için bir proxy (CGLIB alt sınıfı) üretir ve metod çağrılarını aspect'lerden geçirir.
 */
@Configuration
@ComponentScan("org.example")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AppConfig {
}
