package com.miapp.miapp;

import org.springframework.stereotype.Service;

@Service
public class AcercaService {

    private final AcercaRepository repository;

    public AcercaService(AcercaRepository repository) {
        this.repository = repository;
    }

    // Si todavía no se ha guardado nada, devuelve textos de ejemplo
    public AcercaDe obtener() {
        return repository.findById(1).orElseGet(() -> {
            AcercaDe a = new AcercaDe();
            a.setNombreNegocio("Mi Barbería");
            a.setDescripcion("Aquí irá la descripción de tu barbería.");
            a.setDireccion("Dirección por definir");
            a.setTelefono("Teléfono por definir");
            a.setHorarioAtencion("Horario por definir");
            return a;
        });
    }

    public void guardar(AcercaForm form) {
        AcercaDe a = obtener();
        a.setNombreNegocio(form.getNombreNegocio().trim());
        a.setDescripcion(form.getDescripcion().trim());
        a.setDireccion(form.getDireccion().trim());
        a.setTelefono(form.getTelefono().trim());
        a.setHorarioAtencion(form.getHorarioAtencion().trim());
        repository.save(a);
    }
}