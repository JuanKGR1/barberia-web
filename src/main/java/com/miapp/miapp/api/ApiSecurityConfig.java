package com.miapp.miapp.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ApiSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http, ApiErrorSeguridad errores) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> basic.authenticationEntryPoint(errores))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(errores)
                        .accessDeniedHandler(errores))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**")
                        .hasAnyRole("ADMIN", "BARBERO", "CLIENTE")
                        .requestMatchers("/api/productos", "/api/productos/**").hasRole("ADMIN")
                        .anyRequest().authenticated());
        return http.build();
    }
}