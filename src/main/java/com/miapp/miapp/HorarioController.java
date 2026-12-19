package com.miapp.miapp;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

@Controller
public class HorarioController {

    private final BarberoService barberoService;
    private final HorarioService horarioService;

    public HorarioController(BarberoService barberoService, HorarioService horarioService) {
        this.barberoService = barberoService;
        this.horarioService = horarioService;
    }

    @GetMapping("/barbero/horario")
    public String ver(@RequestParam(required = false) String mes,
                      Authentication auth, Model model) {
        PerfilBarbero perfil = barberoService.buscarPorEmail(auth.getName()).orElse(null);
        model.addAttribute("sinPerfil", perfil == null);
        if (perfil == null) {
            return "barbero/horario";
        }

        YearMonth ym = parsearMes(mes);
        LocalDate primero = ym.atDay(1);
        LocalDate inicioGrilla = primero.minusDays(primero.getDayOfWeek().getValue() - 1);
        LocalDate ultimo = ym.atEndOfMonth();
        LocalDate finGrilla = ultimo.plusDays(7 - ultimo.getDayOfWeek().getValue());

        Map<LocalDate, Disponibilidad> disponibilidad =
                horarioService.buscarRango(perfil.getId(), inicioGrilla, finGrilla);

        String nombreMes = ym.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"));
        String titulo = nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1) + " " + ym.getYear();

        model.addAttribute("semanas", construirSemanas(ym, inicioGrilla, finGrilla, disponibilidad));
        model.addAttribute("tituloMes", titulo);
        model.addAttribute("mes", ym.toString());
        model.addAttribute("mesAnterior", ym.minusMonths(1).toString());
        model.addAttribute("mesSiguiente", ym.plusMonths(1).toString());
        model.addAttribute("puedeRetroceder", ym.isAfter(YearMonth.now()));
        model.addAttribute("horas", IntStream.rangeClosed(6, 22)
                .mapToObj(h -> String.format("%02d:00", h)).toList());
        return "barbero/horario";
    }

    @PostMapping("/barbero/horario/guardar")
    public String guardar(@RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) List<LocalDate> fechas,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
                          @RequestParam String mes,
                          Authentication auth, RedirectAttributes redirect) {
        PerfilBarbero perfil = barberoService.buscarPorEmail(auth.getName()).orElseThrow();
        try {
            horarioService.guardar(perfil.getId(), fechas, horaInicio, horaFin);
            redirect.addFlashAttribute("mensaje", "Horario guardado");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/barbero/horario?mes=" + parsearMes(mes);
    }

    @PostMapping("/barbero/horario/quitar")
    public String quitar(@RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) List<LocalDate> fechas,
                         @RequestParam String mes,
                         Authentication auth, RedirectAttributes redirect) {
        PerfilBarbero perfil = barberoService.buscarPorEmail(auth.getName()).orElseThrow();
        try {
            horarioService.quitar(perfil.getId(), fechas);
            redirect.addFlashAttribute("mensaje", "Disponibilidad eliminada en los días marcados");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/barbero/horario?mes=" + parsearMes(mes);
    }

    private YearMonth parsearMes(String mes) {
        if (mes == null) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }

    private List<List<DiaCalendario>> construirSemanas(YearMonth ym, LocalDate desde, LocalDate hasta,
                                                       Map<LocalDate, Disponibilidad> disponibilidad) {
        LocalDate hoy = LocalDate.now();
        List<List<DiaCalendario>> semanas = new ArrayList<>();
        List<DiaCalendario> semana = new ArrayList<>();

        for (LocalDate f = desde; !f.isAfter(hasta); f = f.plusDays(1)) {
            Disponibilidad d = disponibilidad.get(f);
            String horario = (d == null) ? null : d.getHoraInicio() + " - " + d.getHoraFin();
            boolean delMes = f.getMonth().equals(ym.getMonth());
            semana.add(new DiaCalendario(f, delMes, f.isBefore(hoy), horario));

            if (semana.size() == 7) {
                semanas.add(semana);
                semana = new ArrayList<>();
            }
        }
        return semanas;
    }
}