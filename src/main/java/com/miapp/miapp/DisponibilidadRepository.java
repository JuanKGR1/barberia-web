package com.miapp.miapp;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Integer> {
    List<Disponibilidad> findByBarberoIdAndFechaBetween(Integer barberoId, LocalDate desde, LocalDate hasta);
    Optional<Disponibilidad> findByBarberoIdAndFecha(Integer barberoId, LocalDate fecha);
    void deleteByBarberoIdAndFechaIn(Integer barberoId, Collection<LocalDate> fechas);
    List<Disponibilidad> findByFecha(LocalDate fecha);
}