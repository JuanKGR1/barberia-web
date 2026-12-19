package com.miapp.miapp;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class AdminInicioController {

    private final DashboardService dashboard;
    private final UsuarioRepository usuarioRepository;

    public AdminInicioController(DashboardService dashboard, UsuarioRepository usuarioRepository) {
        this.dashboard = dashboard;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/admin/inicio")
    public String inicio(Authentication auth, Model model) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        List<Cita> citas = dashboard.citasDeHoy();

        model.addAttribute("nombre", usuario.getNombre());
        model.addAttribute("fechaHoy", Fechas.fechaLarga(LocalDate.now()));
        model.addAttribute("barberosHoy", dashboard.barberosDisponiblesHoy());
        model.addAttribute("citasHoy", citas);
        model.addAttribute("clientesHoy", citas.stream().map(c -> c.getCliente().getId()).distinct().count());
        model.addAttribute("visitasHoy", dashboard.visitasHoy());
        model.addAttribute("visitasTotales", dashboard.visitasTotales());
        return "admin/inicio";
    }
}