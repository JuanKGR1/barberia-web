package com.miapp.miapp;
// Esta clase es el "guardia" que revisa cada petición. Si el usuario tiene la marca, lo manda a cambiar la contraseña.
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class CambioPasswordInterceptor implements HandlerInterceptor {

    private final UsuarioRepository repository;

    public CambioPasswordInterceptor(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return true;
        }
        boolean debeCambiar = repository.findByEmail(auth.getName())
                .map(Usuario::isDebeCambiarPassword)
                .orElse(false);
        if (debeCambiar) {
            response.sendRedirect(request.getContextPath() + "/cuenta/password");
            return false;
        }
        return true;
    }
}