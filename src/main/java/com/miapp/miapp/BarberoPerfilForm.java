package com.miapp.miapp;

import jakarta.validation.constraints.*;

public class BarberoPerfilForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre es demasiado largo")
    private String nombre;

    @NotNull(message = "La edad es obligatoria")
    @Min(value = 18, message = "La edad mínima es 18")
    @Max(value = 80, message = "La edad máxima es 80")
    private Integer edad;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^[0-9+ ]{7,15}$", message = "Teléfono no válido (solo números, de 7 a 15 dígitos)")
    private String telefono;

    @NotNull(message = "Los años de experiencia son obligatorios")
    @Min(value = 0, message = "No puede ser negativo")
    @Max(value = 60, message = "Valor no válido")
    private Integer aniosExperiencia;

    @NotBlank(message = "La especialidad es obligatoria")
    @Size(max = 100, message = "La especialidad es demasiado larga")
    private String especialidad;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
    private String descripcion;

    // Genera aquí los getters y setters (Alt + Insert)


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getEdad() {
        return edad;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Integer getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(Integer aniosExperiencia) {
        this.aniosExperiencia = aniosExperiencia;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}