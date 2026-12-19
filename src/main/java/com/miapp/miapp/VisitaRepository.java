package com.miapp.miapp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface VisitaRepository extends JpaRepository<Visita, LocalDate> {

    // Si no hay fila para ese día la crea con 1; si ya existe, suma 1
    @Modifying
    @Query(value = "INSERT INTO visitas (fecha, total) VALUES (:fecha, 1) "
            + "ON DUPLICATE KEY UPDATE total = total + 1", nativeQuery = true)
    void registrar(@Param("fecha") LocalDate fecha);

    @Query("SELECT COALESCE(SUM(v.total), 0L) FROM Visita v")
    long totalGeneral();
}