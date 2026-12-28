package com.miapp.miapp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecuperacionServiceTest {

    @Mock
    private UsuarioRepository repository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private GeneradorPassword generador;
    @Mock
    private CorreoService correoService;

    @InjectMocks
    private RecuperacionService service;

    @Test
    void solicitar_noHaceNada_cuandoElCorreoNoEstaRegistrado() {
        when(repository.findByEmail("nadie@ejemplo.com")).thenReturn(Optional.empty());

        service.solicitar("nadie@ejemplo.com");

        verifyNoInteractions(correoService);
        verify(repository, never()).save(any());
    }

    @Test
    void solicitar_guardaLaTemporalYEnviaElCorreo_cuandoElCorreoExiste() {
        Usuario usuario = new Usuario();
        usuario.setEmail("ana@ejemplo.com");
        usuario.setNombre("Ana");
        usuario.setActivo(true);

        when(repository.findByEmail("ana@ejemplo.com")).thenReturn(Optional.of(usuario));
        when(generador.generar()).thenReturn("Abcde12!x");
        when(passwordEncoder.encode("Abcde12!x")).thenReturn("hash-temporal");

        service.solicitar("  Ana@Ejemplo.com ");

        assertEquals("hash-temporal", usuario.getPassword());
        assertTrue(usuario.isDebeCambiarPassword());
        assertNotNull(usuario.getPasswordTemporalExpira());
        verify(correoService).enviarPasswordTemporal(
                eq("ana@ejemplo.com"), eq("Ana"), eq("Abcde12!x"), anyInt());
    }
}