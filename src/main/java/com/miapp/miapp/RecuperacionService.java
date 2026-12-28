package com.miapp.miapp;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RecuperacionService {

    static final int VIGENCIA_MINUTOS = 30;
    static final int ESPERA_MINUTOS = 5;

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final GeneradorPassword generador;
    private final CorreoService correoService;

    public RecuperacionService(UsuarioRepository repository,
                               PasswordEncoder passwordEncoder,
                               GeneradorPassword generador,
                               CorreoService correoService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.generador = generador;
        this.correoService = correoService;
    }

    // Si el correo no existe no hace nada (y quien llama no puede saberlo)
    @Transactional
    public void solicitar(String emailIngresado) {
        if (emailIngresado == null || emailIngresado.isBlank()) {
            return;
        }
        String email = emailIngresado.trim().toLowerCase();
        Optional<Usuario> encontrado = repository.findByEmail(email).filter(Usuario::isActivo);
        if (encontrado.isEmpty()) {
            return;
        }

        Usuario usuario = encontrado.get();
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime vence = usuario.getPasswordTemporalExpira();

        // Límite: una solicitud cada ESPERA_MINUTOS
        if (vence != null && vence.isAfter(ahora.plusMinutes(VIGENCIA_MINUTOS - ESPERA_MINUTOS))) {
            return;
        }

        String temporal = generador.generar();
        usuario.setPassword(passwordEncoder.encode(temporal));
        usuario.setDebeCambiarPassword(true);
        usuario.setPasswordTemporalExpira(ahora.plusMinutes(VIGENCIA_MINUTOS));
        repository.save(usuario);

        // Si el correo falla, la excepción deshace el cambio y la contraseña anterior sigue valiendo
        correoService.enviarPasswordTemporal(usuario.getEmail(), usuario.getNombre(), temporal, VIGENCIA_MINUTOS);
    }
}