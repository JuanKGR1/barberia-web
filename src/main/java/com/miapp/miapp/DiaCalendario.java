package com.miapp.miapp;

import java.time.LocalDate;

public record DiaCalendario(LocalDate fecha, boolean delMes, boolean pasado, String horario) {
}