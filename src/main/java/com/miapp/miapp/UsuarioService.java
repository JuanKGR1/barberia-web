package com.miapp.miapp;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
//Aquí vive la lógica: revisar que el correo no exista, cifrar la contraseña y guardar.
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registrar(RegistroForm form) {
        String email = form.getEmail().trim().toLowerCase();

        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException("Ese correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(form.getNombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(form.getPassword()));
        repository.save(usuario);
    }

    public void cambiarPassword(String email, String actual, String nueva) {
        Usuario usuario = repository.findByEmail(email).orElseThrow();

        if (!passwordEncoder.matches(actual, usuario.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta");
        }
        if (passwordEncoder.matches(nueva, usuario.getPassword())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser distinta de la actual");
        }

        usuario.setPassword(passwordEncoder.encode(nueva));
        usuario.setDebeCambiarPassword(false);
        usuario.setPasswordTemporalExpira(null);
        repository.save(usuario);
    }
}