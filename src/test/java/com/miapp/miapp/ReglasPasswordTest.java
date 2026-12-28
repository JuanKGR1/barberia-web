package com.miapp.miapp;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReglasPasswordTest {

    @ParameterizedTest
    @ValueSource(strings = {"Abcdef1!", "Abcdefg1!x", "Z9$aaaaa"})
    void aceptaContrasenasQueCumplenLasReglas(String password) {
        assertTrue(password.matches(ReglasPassword.REGEX));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Abc1!",         // muy corta
            "Abcdefg1!xy",   // 11 caracteres
            "abcdefg1!",     // sin mayúscula
            "ABCDEFG1!",     // sin minúscula
            "Abcdefgh!",     // sin número
            "Abcdefg12",     // sin símbolo
            "Abc def1!"      // con espacio
    })
    void rechazaContrasenasQueNoCumplen(String password) {
        assertFalse(password.matches(ReglasPassword.REGEX));
    }
}