package com.miapp.miapp;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Controller
public class CitaClienteController {

    private final BarberoService barberoService;
    private final CitaService citaService;
    private final UsuarioRepository usuarioRepository;

    public CitaClienteController(BarberoService barberoService,
                                 CitaService citaService,
                                 UsuarioRepository usuarioRepository) {
        this.barberoService = barberoService;
        this.citaService = citaService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/cliente/barberos/{id}/agenda")
    public String agenda(@PathVariable Integer id,
                         @RequestParam(required = false) String mes,
                         Model model) {
        PerfilBarbero barbero = barberoActivo(id);
        if (barbero == null) {
            return "redirect:/cliente/barberos";
        }

        YearMonth ym = Fechas.parsearMes(mes);
        LocalDate primero = ym.atDay(1);
        LocalDate inicioGrilla = primero.minusDays(primero.getDayOfWeek().getValue() - 1);
        LocalDate ultimo = ym.atEndOfMonth();
        LocalDate finGrilla = ultimo.plusDays(7 - ultimo.getDayOfWeek().getValue());

        Map<LocalDate, Integer> libres = citaService.libresPorDia(id, inicioGrilla, finGrilla);
        LocalDate hoy = LocalDate.now();

        List<List<DiaAgenda>> semanas = new ArrayList<>();
        List<DiaAgenda> semana = new ArrayList<>();
        for (LocalDate f = inicioGrilla; !f.isAfter(finGrilla); f = f.plusDays(1)) {
            Integer n = libres.get(f);
            boolean futuro = !f.isBefore(hoy);
            boolean disponible = futuro && n != null && n > 0;
            boolean completo = futuro && n != null && n == 0;
            boolean delMes = f.getMonth().equals(ym.getMonth());
            semana.add(new DiaAgenda(f, delMes, disponible, completo, n == null ? 0 : n));
            if (semana.size() == 7) {
                semanas.add(semana);
                semana = new ArrayList<>();
            }
        }

        model.addAttribute("barbero", barbero);
        model.addAttribute("semanas", semanas);
        model.addAttribute("tituloMes", Fechas.tituloMes(ym));
        model.addAttribute("mesAnterior", ym.minusMonths(1).toString());
        model.addAttribute("mesSiguiente", ym.plusMonths(1).toString());
        model.addAttribute("puedeRetroceder", ym.isAfter(YearMonth.now()));
        return "cliente/agenda";
    }

    @GetMapping("/cliente/barberos/{id}/horas")
    public String horas(@PathVariable Integer id,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        Model model) {
        PerfilBarbero barbero = barberoActivo(id);
        if (barbero == null) {
            return "redirect:/cliente/barberos";
        }
        model.addAttribute("barbero", barbero);
        model.addAttribute("fecha", fecha);
        model.addAttribute("fechaTexto", Fechas.fechaLarga(fecha));
        model.addAttribute("mes", YearMonth.from(fecha).toString());
        model.addAttribute("horas", citaService.horasLibres(id, fecha));
        return "cliente/horas";
    }

    @PostMapping("/cliente/citas")
    public String agendar(@RequestParam Integer barberoId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora,
                          Authentication auth, RedirectAttributes redirect) {
        Usuario cliente = clienteActual(auth);
        try {
            citaService.agendar(cliente.getId(), barberoId, fecha, hora);
            redirect.addFlashAttribute("mensaje", "¡Cita agendada!");
            return "redirect:/cliente/citas";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/barberos/" + barberoId + "/horas?fecha=" + fecha;
        }
    }

    @GetMapping("/cliente/citas")
    public String misCitas(Authentication auth, Model model) {
        model.addAttribute("citas", citaService.deCliente(clienteActual(auth).getId()));
        return "cliente/citas";
    }

    @PostMapping("/cliente/citas/{id}/cancelar")
    public String cancelar(@PathVariable Integer id, Authentication auth, RedirectAttributes redirect) {
        try {
            citaService.cancelarComoCliente(id, clienteActual(auth).getId());
            redirect.addFlashAttribute("mensaje", "Cita cancelada");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cliente/citas";
    }

    private Usuario clienteActual(Authentication auth) {
        return usuarioRepository.findByEmail(auth.getName()).orElseThrow();
    }

    // Devuelve el barbero solo si existe y no está bloqueado
    private PerfilBarbero barberoActivo(Integer id) {
        try {
            PerfilBarbero barbero = barberoService.buscar(id);
            return barbero.getUsuario().isActivo() ? barbero : null;
        } catch (NoSuchElementException e) {
            return null;
        }
    }
}