package com.miapp.miapp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AcercaForm {

    @NotBlank(message = "El nombre del negocio es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombreNegocio;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 1000, message = "Máximo 1000 caracteres")
    private String descripcion;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String direccion;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 30, message = "Máximo 30 caracteres")
    private String telefono;

    @NotBlank(message = "El horario de atención es obligatorio")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String horarioAtencion;

    // Genera aquí los getters y setters (Alt + Insert)


    public String getNombreNegocio() {
        return nombreNegocio;
    }

    public void setNombreNegocio(String nombreNegocio) {
        this.nombreNegocio = nombreNegocio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getHorarioAtencion() {
        return horarioAtencion;
    }

    public void setHorarioAtencion(String horarioAtencion) {
        this.horarioAtencion = horarioAtencion;
    }
}