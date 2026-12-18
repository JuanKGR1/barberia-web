package com.miapp.miapp;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelController {

    private final UsuarioRepository repository;

    public PanelController(UsuarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/panel")
    public String panel(Authentication auth) {
        String rol = auth.getAuthorities().iterator().next().getAuthority();
        return switch (rol) {
            case "ROLE_ADMIN" -> "redirect:/admin/inicio";
            case "ROLE_BARBERO" -> "redirect:/barbero/inicio";
            default -> "redirect:/cliente/inicio";
        };
    }

    @GetMapping("/admin/inicio")
    public String admin(Authentication auth, Model model) {
        return vista(auth, model, "admin/inicio");
    }

    @GetMapping("/barbero/inicio")
    public String barbero(Authentication auth, Model model) {
        return vista(auth, model, "barbero/inicio");
    }

    @GetMapping("/cliente/inicio")
    public String cliente(Authentication auth, Model model) {
        return vista(auth, model, "cliente/inicio");
    }

    private String vista(Authentication auth, Model model, String plantilla) {
        Usuario usuario = repository.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("nombre", usuario.getNombre());
        return plantilla;
    }
}