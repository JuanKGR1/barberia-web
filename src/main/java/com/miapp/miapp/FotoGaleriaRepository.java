package com.miapp.miapp;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FotoGaleriaRepository extends JpaRepository<FotoGaleria, Integer> {
    List<FotoGaleria> findAllByOrderByIdAsc();
}