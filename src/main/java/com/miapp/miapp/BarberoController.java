package com.miapp.miapp;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BarberoController {

    private final BarberoService service;

    public BarberoController(BarberoService service) {
        this.service = service;
    }

    @GetMapping("/barbero/perfil")
    public String miPerfil(Authentication auth, Model model) {
        model.addAttribute("perfil", service.buscarPorEmail(auth.getName()).orElse(null));
        return "barbero/perfil";
    }

    @GetMapping("/cliente/barberos")
    public String lista(Model model) {
        model.addAttribute("barberos", service.listarActivos());
        return "cliente/barberos";
    }
}