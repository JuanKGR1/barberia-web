package com.miapp.miapp;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
//En esta clase Es la capa que habla con MySQL. No necesitas escribir SQL
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    boolean existsByEmail(String email);
    Optional<Usuario> findByEmail(String email);
    List<Usuario> findByRolAndActivoTrueOrderByNombreAsc(String rol);
}