package com.miapp.miapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final CambioPasswordInterceptor cambioPasswordInterceptor;

    @Value("${app.uploads.dir}")
    private String uploadsDir;

    public WebConfig(CambioPasswordInterceptor cambioPasswordInterceptor) {
        this.cambioPasswordInterceptor = cambioPasswordInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(cambioPasswordInterceptor)
                .excludePathPatterns("/cuenta/password", "/login", "/logout",
                        "/uploads/**", "/css/**", "/static/js/**", "/images/**",
                        "/favicon.ico", "/error");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path carpeta = Paths.get(uploadsDir).toAbsolutePath();
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear la carpeta de imágenes", e);
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(carpeta.toUri().toString());
    }
}