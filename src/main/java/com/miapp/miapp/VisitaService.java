package com.miapp.miapp;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class VisitaService {

    private final VisitaRepository repository;

    public VisitaService(VisitaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void registrar() {
        repository.registrar(LocalDate.now());
    }

    public int hoy() {
        return repository.findById(LocalDate.now()).map(Visita::getTotal).orElse(0);
    }

    public long total() {
        return repository.totalGeneral();
    }
}