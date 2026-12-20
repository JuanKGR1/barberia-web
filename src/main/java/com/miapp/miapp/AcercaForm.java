package com.miapp.miapp;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AcercaForm {

    @NotBlank(message = "El nombre del negocio es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombreNegocio;

    @Size(max = 150, message = "Máximo 150 caracteres")
    private String eslogan;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 1000, message = "Máximo 1000 caracteres")
    private String descripcion;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String direccion;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 30, message = "Máximo 30 caracteres")
    private String telefono;

    @Email(message = "El correo no es válido")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String correo;

    @NotBlank(message = "El horario de atención es obligatorio")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String horarioAtencion;

    @Size(max = 255, message = "Máximo 255 caracteres")
    @Pattern(regexp = "^$|^https?://\\S+$", message = "Debe ser un enlace que empiece por https://")
    private String instagram;

    @Size(max = 255, message = "Máximo 255 caracteres")
    @Pattern(regexp = "^$|^https?://\\S+$", message = "Debe ser un enlace que empiece por https://")
    private String facebook;

    @Size(max = 255, message = "Máximo 255 caracteres")
    @Pattern(regexp = "^$|^https?://\\S+$", message = "Debe ser un enlace que empiece por https://")
    private String tiktok;

    @Pattern(regexp = "^$|^[0-9]{8,15}$",
            message = "Solo números, con el código de país y sin + ni espacios")
    private String whatsapp;

    // Genera aquí los getters y setters (Alt + Insert)


    public String getNombreNegocio() {
        return nombreNegocio;
    }

    public void setNombreNegocio(String nombreNegocio) {
        this.nombreNegocio = nombreNegocio;
    }

    public String getEslogan() {
        return eslogan;
    }

    public void setEslogan(String eslogan) {
        this.eslogan = eslogan;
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

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getHorarioAtencion() {
        return horarioAtencion;
    }

    public void setHorarioAtencion(String horarioAtencion) {
        this.horarioAtencion = horarioAtencion;
    }

    public String getInstagram() {
        return instagram;
    }

    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }

    public String getFacebook() {
        return facebook;
    }

    public void setFacebook(String facebook) {
        this.facebook = facebook;
    }

    public String getTiktok() {
        return tiktok;
    }

    public void setTiktok(String tiktok) {
        this.tiktok = tiktok;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }
}