package com.miapp.miapp;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class GeneradorPassword {

    private static final String MINUSCULAS = "abcdefghjkmnpqrstuvwxyz";
    private static final String MAYUSCULAS = "ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final String NUMEROS = "23456789";
    private static final String SIMBOLOS = "!@#$%&*?";

    private final SecureRandom random = new SecureRandom();

    public String generar() {
        String todos = MINUSCULAS + MAYUSCULAS + NUMEROS + SIMBOLOS;

        List<Character> caracteres = new ArrayList<>();
        caracteres.add(MINUSCULAS.charAt(random.nextInt(MINUSCULAS.length())));
        caracteres.add(MAYUSCULAS.charAt(random.nextInt(MAYUSCULAS.length())));
        caracteres.add(NUMEROS.charAt(random.nextInt(NUMEROS.length())));
        caracteres.add(SIMBOLOS.charAt(random.nextInt(SIMBOLOS.length())));

        while (caracteres.size() < ReglasPassword.MAX) {
            caracteres.add(todos.charAt(random.nextInt(todos.length())));
        }
        Collections.shuffle(caracteres, random);

        StringBuilder sb = new StringBuilder();
        for (char c : caracteres) {
            sb.append(c);
        }
        return sb.toString();
    }
}