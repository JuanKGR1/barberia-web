package com.miapp.miapp;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "visitas")
public class Visita {

    @Id
    private LocalDate fecha;

    @Column(nullable = false)
    private Integer total;

    // Genera aquí los getters y setters (Alt + Insert)


    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }
}