package com.miapp.miapp.api;
// Esta clase es el esquema de salida. Así nunca exponemos la entidad de la base de datos directamente.
import com.miapp.miapp.Producto;

import java.math.BigDecimal;

public record ProductoResponse(Integer id, String nombre, BigDecimal precio,
                               String imagen, String imagenUrl) {

    public static ProductoResponse desde(Producto p) {
        String url = (p.getImagen() == null) ? null : "/uploads/" + p.getImagen();
        return new ProductoResponse(p.getId(), p.getNombre(), p.getPrecio(), p.getImagen(), url);
    }
}