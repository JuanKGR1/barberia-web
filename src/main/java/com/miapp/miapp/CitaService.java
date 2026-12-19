package com.miapp.miapp;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CitaService {

    public static final String AGENDADA = "AGENDADA";
    public static final String CANCELADA = "CANCELADA";

    private final CitaRepository citaRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final PerfilBarberoRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;

    public CitaService(CitaRepository citaRepository,
                       DisponibilidadRepository disponibilidadRepository,
                       PerfilBarberoRepository perfilRepository,
                       UsuarioRepository usuarioRepository) {
        this.citaRepository = citaRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ----- Consultas -----

    public List<LocalTime> horasLibres(Integer barberoId, LocalDate fecha) {
        return disponibilidadRepository.findByBarberoIdAndFecha(barberoId, fecha)
                .map(d -> {
                    Set<LocalTime> ocupadas = citaRepository
                            .findByBarberoIdAndFechaAndEstadoOrderByHoraAsc(barberoId, fecha, AGENDADA)
                            .stream().map(Cita::getHora).collect(Collectors.toSet());
                    return calcularLibres(d, ocupadas);
                })
                .orElse(List.of());
    }

    // Para cada día con horario, cuántas horas libres quedan
    public Map<LocalDate, Integer> libresPorDia(Integer barberoId, LocalDate desde, LocalDate hasta) {
        Map<LocalDate, Set<LocalTime>> ocupadas = new HashMap<>();
        for (Cita c : citaRepository.findByBarberoIdAndFechaBetweenAndEstado(barberoId, desde, hasta, AGENDADA)) {
            ocupadas.computeIfAbsent(c.getFecha(), k -> new HashSet<>()).add(c.getHora());
        }
        Map<LocalDate, Integer> resultado = new HashMap<>();
        for (Disponibilidad d : disponibilidadRepository.findByBarberoIdAndFechaBetween(barberoId, desde, hasta)) {
            Set<LocalTime> ocupadasDia = ocupadas.getOrDefault(d.getFecha(), Set.of());
            resultado.put(d.getFecha(), calcularLibres(d, ocupadasDia).size());
        }
        return resultado;
    }

    public List<Cita> delDia(Integer barberoId, LocalDate fecha) {
        return citaRepository.findByBarberoIdAndFechaAndEstadoOrderByHoraAsc(barberoId, fecha, AGENDADA);
    }

    public List<Cita> todasDelDia(LocalDate fecha) {
        return citaRepository.findByFechaOrderByHoraAsc(fecha);
    }

    public List<Cita> deCliente(Integer clienteId) {
        return citaRepository.findByClienteIdOrderByFechaDescHoraDesc(clienteId);
    }

    // ----- Acciones -----

    @Transactional
    public void agendar(Integer clienteId, Integer barberoId, LocalDate fecha, LocalTime hora) {
        Usuario cliente = usuarioRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        if (!"CLIENTE".equals(cliente.getRol()) || !cliente.isActivo()) {
            throw new IllegalArgumentException("El usuario seleccionado no es un cliente activo");
        }
        PerfilBarbero barbero = perfilRepository.findById(barberoId)
                .orElseThrow(() -> new IllegalArgumentException("Barbero no encontrado"));
        if (!barbero.getUsuario().isActivo()) {
            throw new IllegalArgumentException("Este barbero no está disponible");
        }
        if (!horasLibres(barberoId, fecha).contains(hora)) {
            throw new IllegalArgumentException("Esa hora ya no está disponible. Elige otra");
        }
        if (citaRepository.existsByClienteIdAndFechaAndHoraAndEstado(clienteId, fecha, hora, AGENDADA)) {
            throw new IllegalArgumentException("El cliente ya tiene otra cita a esa hora");
        }

        Cita cita = new Cita();
        cita.setCliente(cliente);
        cita.setBarbero(barbero);
        cita.setFecha(fecha);
        cita.setHora(hora);
        try {
            citaRepository.saveAndFlush(cita);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Esa hora acaba de ser reservada por otra persona. Elige otra");
        }
    }

    @Transactional
    public Cita cancelarComoCliente(Integer citaId, Integer clienteId) {
        Cita cita = buscar(citaId);
        if (!cita.getCliente().getId().equals(clienteId)) {
            throw new IllegalArgumentException("No puedes cancelar esta cita");
        }
        if (!AGENDADA.equals(cita.getEstado())) {
            throw new IllegalArgumentException("La cita ya no está agendada");
        }
        if (cita.isPasada()) {
            throw new IllegalArgumentException("No puedes cancelar una cita que ya pasó");
        }
        cita.setEstado(CANCELADA);
        return citaRepository.save(cita);
    }

    @Transactional
    public Cita cancelarComoAdmin(Integer citaId) {
        Cita cita = buscar(citaId);
        if (!AGENDADA.equals(cita.getEstado())) {
            throw new IllegalArgumentException("La cita ya no está agendada");
        }
        cita.setEstado(CANCELADA);
        return citaRepository.save(cita);
    }

    private Cita buscar(Integer id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La cita no existe"));
    }

    // Horas en punto dentro del horario del barbero, sin las ocupadas ni las que ya pasaron
    private List<LocalTime> calcularLibres(Disponibilidad d, Set<LocalTime> ocupadas) {
        LocalDate hoy = LocalDate.now();
        if (d.getFecha().isBefore(hoy)) {
            return List.of();
        }
        LocalTime ahora = LocalTime.now();
        List<LocalTime> libres = new ArrayList<>();
        for (LocalTime h = d.getHoraInicio(); !h.plusHours(1).isAfter(d.getHoraFin()); h = h.plusHours(1)) {
            if (ocupadas.contains(h)) {
                continue;
            }
            if (d.getFecha().equals(hoy) && !h.isAfter(ahora)) {
                continue;
            }
            libres.add(h);
        }
        return libres;
    }
}