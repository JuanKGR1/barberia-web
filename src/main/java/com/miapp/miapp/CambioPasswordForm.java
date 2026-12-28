package com.miapp.miapp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CambioPasswordForm {

    @NotBlank(message = "Escribe tu contraseña actual")
    private String passwordActual;

    @NotBlank(message = "Escribe la nueva contraseña")
    @Pattern(regexp = ReglasPassword.REGEX, message = ReglasPassword.MENSAJE)
    private String passwordNueva;

    @NotBlank(message = "Confirma la nueva contraseña")
    private String confirmacion;

    // Genera aquí los getters y setters (Alt + Insert)


    public String getPasswordActual() {
        return passwordActual;
    }

    public void setPasswordActual(String passwordActual) {
        this.passwordActual = passwordActual;
    }

    public String getPasswordNueva() {
        return passwordNueva;
    }

    public void setPasswordNueva(String passwordNueva) {
        this.passwordNueva = passwordNueva;
    }

    public String getConfirmacion() {
        return confirmacion;
    }

    public void setConfirmacion(String confirmacion) {
        this.confirmacion = confirmacion;
    }
}