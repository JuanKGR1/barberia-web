package com.miapp.miapp;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final AcercaService acercaService;
    private final VisitaService visitaService;

    public HomeController(AcercaService acercaService, VisitaService visitaService) {
        this.acercaService = acercaService;
        this.visitaService = visitaService;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        // Una visita por sesión: recargar la página no suma
        if (session.getAttribute("visitaContada") == null) {
            visitaService.registrar();
            session.setAttribute("visitaContada", true);
        }
        model.addAttribute("acerca", acercaService.obtener());
        return "inicio";
    }
}