package com.miapp.miapp;

public final class ReglasPassword {

    public static final int MIN = 8;
    public static final int MAX = 10;

    private static final String SIMBOLOS = "!@#$%^&*()_+\\-=\\[\\]{};:,.?";

    // Largo permitido, sin espacios, con minúscula, mayúscula, número y símbolo
    public static final String REGEX =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[" + SIMBOLOS + "])"
                    + "[A-Za-z0-9" + SIMBOLOS + "]{" + MIN + "," + MAX + "}$";

    public static final String MENSAJE =
            "La contraseña debe tener de " + MIN + " a " + MAX + " caracteres, sin espacios, "
                    + "con al menos una minúscula, una mayúscula, un número y un símbolo (! @ # $ % & * ? . , _ - + =)";

    private ReglasPassword() {
    }
}