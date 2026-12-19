package com.miapp.miapp;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;

public final class Fechas {

    private static final Locale ES = Locale.forLanguageTag("es");

    private Fechas() {
    }

    public static YearMonth parsearMes(String mes) {
        if (mes == null) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }

    public static String tituloMes(YearMonth ym) {
        String nombre = ym.getMonth().getDisplayName(TextStyle.FULL, ES);
        return nombre.substring(0, 1).toUpperCase() + nombre.substring(1) + " " + ym.getYear();
    }

    public static String fechaLarga(LocalDate fecha) {
        String texto = fecha.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", ES));
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}