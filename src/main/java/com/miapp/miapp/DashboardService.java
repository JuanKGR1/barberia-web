package com.miapp.miapp;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    public record BarberoHoy(String nombre, String horario, int libres) {
    }

    private final DisponibilidadRepository disponibilidadRepository;
    private final CitaService citaService;
    private final VisitaService visitaService;

    public DashboardService(DisponibilidadRepository disponibilidadRepository,
                            CitaService citaService,
                            VisitaService visitaService) {
        this.disponibilidadRepository = disponibilidadRepository;
        this.citaService = citaService;
        this.visitaService = visitaService;
    }

    // Barberos activos que trabajan hoy, con cuántas horas libres les quedan
    public List<BarberoHoy> barberosDisponiblesHoy() {
        LocalDate hoy = LocalDate.now();
        List<BarberoHoy> lista = new ArrayList<>();
        for (Disponibilidad d : disponibilidadRepository.findByFecha(hoy)) {
            PerfilBarbero barbero = d.getBarbero();
            if (!barbero.getUsuario().isActivo()) {
                continue;
            }
            int libres = citaService.horasLibres(barbero.getId(), hoy).size();
            lista.add(new BarberoHoy(barbero.getUsuario().getNombre(),
                    d.getHoraInicio() + " - " + d.getHoraFin(), libres));
        }
        lista.sort(Comparator.comparing(BarberoHoy::nombre));
        return lista;
    }

    public List<Cita> citasDeHoy() {
        return citaService.todasDelDia(LocalDate.now()).stream()
                .filter(c -> CitaService.AGENDADA.equals(c.getEstado()))
                .toList();
    }

    public int visitasHoy() {
        return visitaService.hoy();
    }

    public long visitasTotales() {
        return visitaService.total();
    }
}