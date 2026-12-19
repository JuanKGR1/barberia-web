package com.miapp.miapp;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class PanelController {

    private final UsuarioRepository repository;
    private final BarberoService barberoService;
    private final CitaService citaService;

    public PanelController(UsuarioRepository repository,
                           BarberoService barberoService,
                           CitaService citaService) {
        this.repository = repository;
        this.barberoService = barberoService;
        this.citaService = citaService;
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
    public String barbero(@RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                          Authentication auth, Model model) {
        LocalDate dia = (fecha != null) ? fecha : LocalDate.now();
        PerfilBarbero perfil = barberoService.buscarPorEmail(auth.getName()).orElse(null);

        model.addAttribute("perfil", perfil);
        model.addAttribute("citas", perfil == null ? List.of() : citaService.delDia(perfil.getId(), dia));
        model.addAttribute("tituloDia", Fechas.fechaLarga(dia));
        model.addAttribute("esHoy", dia.equals(LocalDate.now()));
        model.addAttribute("anterior", dia.minusDays(1).toString());
        model.addAttribute("siguiente", dia.plusDays(1).toString());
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