package com.miapp.miapp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RecuperacionController {

    private static final Logger log = LoggerFactory.getLogger(RecuperacionController.class);

    private final RecuperacionService service;

    public RecuperacionController(RecuperacionService service) {
        this.service = service;
    }

    @GetMapping("/recuperar")
    public String formulario() {
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String solicitar(@RequestParam String email) {
        try {
            service.solicitar(email);
        } catch (RuntimeException e) {
            // El error queda en el registro del servidor, pero a la persona se le muestra la misma respuesta
            log.error("No se pudo procesar la recuperación de contraseña", e);
        }
        return "redirect:/recuperar?enviado";
    }
}