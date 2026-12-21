package com.miapp.miapp.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class ApiErrorSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    // 401: no se enviaron credenciales o son incorrectas
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException exception) throws IOException {
        response.setHeader("WWW-Authenticate", "Basic realm=\"API\"");
        escribir(request, response, HttpStatus.UNAUTHORIZED, "No autenticado",
                "Debes enviar credenciales válidas (correo y contraseña) con autenticación Basic.");
    }

    // 403: está autenticado, pero su rol no tiene permiso
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException {
        escribir(request, response, HttpStatus.FORBIDDEN, "Acceso denegado",
                "Tu rol no tiene permiso para realizar esta operación.");
    }

    private void escribir(HttpServletRequest request, HttpServletResponse response,
                          HttpStatus estado, String titulo, String detalle) throws IOException {
        response.setStatus(estado.value());
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        String json = """
                {"type":"about:blank","title":"%s","status":%d,"detail":"%s","instance":"%s","timestamp":"%s"}
                """.formatted(titulo, estado.value(), detalle, escapar(request.getRequestURI()), Instant.now());
        response.getWriter().write(json);
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}