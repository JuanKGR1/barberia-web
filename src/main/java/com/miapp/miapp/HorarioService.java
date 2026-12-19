package com.miapp.miapp;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HorarioService {

    private final DisponibilidadRepository repository;
    private final PerfilBarberoRepository perfilRepository;

    public HorarioService(DisponibilidadRepository repository,
                          PerfilBarberoRepository perfilRepository) {
        this.repository = repository;
        this.perfilRepository = perfilRepository;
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
        if (!vigentes.isEmpty()) {
            repository.deleteByBarberoIdAndFechaIn(barberoId, vigentes);
        }
    }
}