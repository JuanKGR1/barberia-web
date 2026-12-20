package com.miapp.miapp;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final VisitaService visitaService;
    private final GaleriaService galeriaService;
    private final BarberoService barberoService;

    public HomeController(VisitaService visitaService,
                          GaleriaService galeriaService,
                          BarberoService barberoService) {
        this.visitaService = visitaService;
        this.galeriaService = galeriaService;
        this.barberoService = barberoService;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        // Una visita por sesión: recargar la página no suma
        if (session.getAttribute("visitaContada") == null) {
            visitaService.registrar();
            session.setAttribute("visitaContada", true);
        }
        model.addAttribute("galeria", galeriaService.listar());
        model.addAttribute("equipo", barberoService.listarActivos());
        return "inicio";
    }
}