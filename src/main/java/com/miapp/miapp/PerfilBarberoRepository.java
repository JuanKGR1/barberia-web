package com.miapp.miapp;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PerfilBarberoRepository extends JpaRepository<PerfilBarbero, Integer> {
    List<PerfilBarbero> findAllByOrderByUsuarioNombreAsc();
    List<PerfilBarbero> findByUsuarioActivoTrueOrderByUsuarioNombreAsc();
    Optional<PerfilBarbero> findByUsuarioEmail(String email);
}