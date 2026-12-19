package com.miapp.miapp;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Integer> {
    List<Cita> findByBarberoIdAndFechaAndEstadoOrderByHoraAsc(Integer barberoId, LocalDate fecha, String estado);
    List<Cita> findByBarberoIdAndFechaBetweenAndEstado(Integer barberoId, LocalDate desde, LocalDate hasta, String estado);
    List<Cita> findByFechaOrderByHoraAsc(LocalDate fecha);
    List<Cita> findByClienteIdOrderByFechaDescHoraDesc(Integer clienteId);
    boolean existsByClienteIdAndFechaAndHoraAndEstado(Integer clienteId, LocalDate fecha, LocalTime hora, String estado);
}