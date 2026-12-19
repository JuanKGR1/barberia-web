package com.miapp.miapp;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
public class CitaAdminController {

    private final CitaService citaService;
    private final BarberoService barberoService;
    private final UsuarioRepository usuarioRepository;

    public CitaAdminController(CitaService citaService,
                               BarberoService barberoService,
                               UsuarioRepository usuarioRepository) {
        this.citaService = citaService;
        this.barberoService = barberoService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/admin/citas")
    public String listar(@RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                         Model model) {
        LocalDate dia = (fecha != null) ? fecha : LocalDate.now();
        model.addAttribute("citas", citaService.todasDelDia(dia));
        model.addAttribute("fecha", dia);
        model.addAttribute("tituloDia", Fechas.fechaLarga(dia));
        model.addAttribute("esHoy", dia.equals(LocalDate.now()));
        model.addAttribute("anterior", dia.minusDays(1).toString());
        model.addAttribute("siguiente", dia.plusDays(1).toString());
        return "admin/citas";
    }

    @GetMapping("/admin/citas/nueva")
    public String nueva(@RequestParam(required = false) Integer clienteId,
                        @RequestParam(required = false) Integer barberoId,
                        @RequestParam(required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        Model model) {
        model.addAttribute("clientes", usuarioRepository.findByRolAndActivoTrueOrderByNombreAsc("CLIENTE"));
        model.addAttribute("barberos", barberoService.listarActivos());
        model.addAttribute("clienteId", clienteId);
        model.addAttribute("barberoId", barberoId);
        model.addAttribute("fecha", fecha);
        model.addAttribute("hoy", LocalDate.now());
        if (clienteId != null && barberoId != null && fecha != null) {
            model.addAttribute("horas", citaService.horasLibres(barberoId, fecha));
        }
        return "admin/cita-nueva";
    }

    @PostMapping("/admin/citas")
    public String crear(@RequestParam Integer clienteId,
                        @RequestParam Integer barberoId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora,
                        RedirectAttributes redirect) {
        try {
            citaService.agendar(clienteId, barberoId, fecha, hora);
            redirect.addFlashAttribute("mensaje", "Cita agendada");
            return "redirect:/admin/citas?fecha=" + fecha;
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/citas/nueva?clienteId=" + clienteId
                    + "&barberoId=" + barberoId + "&fecha=" + fecha;
        }
    }

    @PostMapping("/admin/citas/{id}/cancelar")
    public String cancelar(@PathVariable Integer id,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                           RedirectAttributes redirect) {
        try {
            citaService.cancelarComoAdmin(id);
            redirect.addFlashAttribute("mensaje", "Cita cancelada");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/citas?fecha=" + fecha;
    }
}