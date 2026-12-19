package com.miapp.miapp;

import java.time.LocalDate;

public record DiaAgenda(LocalDate fecha, boolean delMes, boolean disponible, boolean completo, int libres) {
}