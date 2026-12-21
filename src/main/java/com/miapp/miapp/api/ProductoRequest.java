package com.miapp.miapp.api;
// Esta clase es el esquema de entrada. Un record es una clase compacta para datos: no necesita getters ni setters.
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        String nombre,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
        @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 8 enteros y 2 decimales")
        BigDecimal precio,

        @Size(max = 255, message = "El nombre de la imagen es demasiado largo")
        @Pattern(regexp = "^[\\w.-]+\\.(jpg|jpeg|png|webp)$",
                message = "La imagen debe ser un nombre de archivo .jpg, .jpeg, .png o .webp")
        String imagen
) {
}