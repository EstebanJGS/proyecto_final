package com.upiiz.plantillas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registra el interceptor de autenticacion sobre las rutas del administrador.
 * Las rutas publicas (registro, login y recursos estaticos) quedan libres.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor())
                .addPathPatterns(
                        "/inicio",
                        "/carreras",
                        "/aspirantes",
                        "/constancias",
                        "/api/carreras/**",
                        "/api/aspirantes/**"
                );
    }
}
