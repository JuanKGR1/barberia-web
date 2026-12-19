package com.miapp.miapp;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HorarioService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DisponibilidadRepository repository;
    private final PerfilBarberoRepository perfilRepository;
    private final CitaRepository citaRepository;

    public HorarioService(DisponibilidadRepository repository,
                          PerfilBarberoRepository perfilRepository,
                          CitaRepository citaRepository) {
        this.repository = repository;
        this.perfilRepository = perfilRepository;
        this.citaRepository = citaRepository;
    }

    public Map<LocalDate, Disponibilidad> buscarRango(Integer barberoId, LocalDate desde, LocalDate hasta) {
        Map<LocalDate, Disponibilidad> mapa = new HashMap<>();
        for (Disponibilidad d : repository.findByBarberoIdAndFechaBetween(barberoId, desde, hasta)) {
            mapa.put(d.getFecha(), d);
        }
        return mapa;
    }

    @Transactional
    public void guardar(Integer barberoId, List<LocalDate> fechas, LocalTime inicio, LocalTime fin) {
        if (fechas == null || fechas.isEmpty()) {
            throw new IllegalArgumentException("Marca al menos un día en el calendario");
        }
        if (!inicio.isBefore(fin)) {
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin");
        }

        LocalDate hoy = LocalDate.now();
        PerfilBarbero barbero = perfilRepository.findById(barberoId).orElseThrow();

        for (LocalDate fecha : fechas) {
            if (fecha.isBefore(hoy)) {
                throw new IllegalArgumentException("No puedes modificar días que ya pasaron");
            }
            // No dejar citas agendadas fuera del nuevo horario
            List<Cita> citas = citaRepository.findByBarberoIdAndFechaAndEstadoOrderByHoraAsc(
                    barberoId, fecha, CitaService.AGENDADA);
            for (Cita c : citas) {
                if (c.getHora().isBefore(inicio) || c.getHora().plusHours(1).isAfter(fin)) {
                    throw new IllegalArgumentException("El " + fecha.format(FORMATO)
                            + " tiene citas agendadas fuera de ese horario. "
                            + "Pide al administrador que las cancele primero");
                }
            }

            Disponibilidad d = repository.findByBarberoIdAndFecha(barberoId, fecha)
                    .orElseGet(Disponibilidad::new);
            d.setBarbero(barbero);
            d.setFecha(fecha);
            d.setHoraInicio(inicio);
            d.setHoraFin(fin);
            repository.save(d);
        }
    }

    @Transactional
    public void quitar(Integer barberoId, List<LocalDate> fechas) {
        if (fechas == null || fechas.isEmpty()) {
            throw new IllegalArgumentException("Marca al menos un día en el calendario");
        }
        LocalDate hoy = LocalDate.now();
        List<LocalDate> vigentes = fechas.stream().filter(f -> !f.isBefore(hoy)).toList();

        for (LocalDate fecha : vigentes) {
            boolean hayCitas = !citaRepository.findByBarberoIdAndFechaAndEstadoOrderByHoraAsc(
                    barberoId, fecha, CitaService.AGENDADA).isEmpty();
            if (hayCitas) {
                throw new IllegalArgumentException("No puedes quitar el " + fecha.format(FORMATO)
                        + ": tiene citas agendadas. Pide al administrador que las cancele primero");
            }
        }
        if (!vigentes.isEmpty()) {
            repository.deleteByBarberoIdAndFechaIn(barberoId, vigentes);
        }
    }
}