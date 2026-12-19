package com.miapp.miapp;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class BarberoNuevoForm extends BarberoPerfilForm {

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    private String email;

    // Genera aquí el getter y el setter de email (Alt + Insert)


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}