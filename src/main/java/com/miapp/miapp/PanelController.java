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
    public String panel(Authentication authentication, Model model) {
        Usuario usuario = repository.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("nombre", usuario.getNombre());
        return "panel";
    }
}