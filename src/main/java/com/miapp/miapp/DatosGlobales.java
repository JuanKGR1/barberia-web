package com.miapp.miapp;
// Esta clase Entrega a todas las pantallas los datos del negocio, el rol y la página actual.
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class DatosGlobales {

    private final AcercaService acercaService;
    private final UsuarioRepository usuarioRepository;

    public DatosGlobales(AcercaService acercaService, UsuarioRepository usuarioRepository) {
        this.acercaService = acercaService;
        this.usuarioRepository = usuarioRepository;
    }

    @ModelAttribute("negocio")
    public AcercaDe negocio() {
        try {
            return acercaService.obtener();
        } catch (RuntimeException e) {
            AcercaDe respaldo = new AcercaDe();
            respaldo.setNombreNegocio("Barbería");
            respaldo.setDescripcion("");
            respaldo.setDireccion("");
            respaldo.setTelefono("");
            respaldo.setHorarioAtencion("");
            return respaldo;
        }
    }

    @ModelAttribute("sesionIniciada")
    public boolean sesionIniciada(Principal principal) {
        return principal != null;
    }

    @ModelAttribute("usuarioNombre")
    public String usuarioNombre(Principal principal) {
        if (principal == null) {
            return null;
        }
        try {
            return usuarioRepository.findByEmail(principal.getName())
                    .map(Usuario::getNombre)
                    .orElse(null);
        } catch (RuntimeException e) {
            return null;
        }
    }

    // ADMIN, BARBERO o CLIENTE (null si no hay sesión)
    @ModelAttribute("rol")
    public String rol(Principal principal) {
        if (principal instanceof Authentication auth && !auth.getAuthorities().isEmpty()) {
            return auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        }
        return null;
    }

    @ModelAttribute("uriActual")
    public String uriActual(HttpServletRequest request) {
        return request.getRequestURI();
    }
}