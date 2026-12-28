package com.miapp.miapp;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class BarberoService {

    private static final String CARACTERES = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    private final PerfilBarberoRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final ArchivoService archivoService;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public BarberoService(PerfilBarberoRepository perfilRepository,
                          UsuarioRepository usuarioRepository,
                          ArchivoService archivoService,
                          PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.archivoService = archivoService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<PerfilBarbero> listarTodos() {
        return perfilRepository.findAllByOrderByUsuarioNombreAsc();
    }

    public List<PerfilBarbero> listarActivos() {
        return perfilRepository.findByUsuarioActivoTrueOrderByUsuarioNombreAsc();
    }

    public PerfilBarbero buscar(Integer id) {
        return perfilRepository.findById(id).orElseThrow();
    }

    public Optional<PerfilBarbero> buscarPorEmail(String email) {
        return perfilRepository.findByUsuarioEmail(email);
    }

    // Devuelve la contraseña temporal generada
    @Transactional
    public String crear(BarberoNuevoForm form, MultipartFile foto) {
        String email = form.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Ese correo ya está registrado");
        }
        String nombreFoto = archivoService.guardarImagen(foto);
        String temporal = generarPasswordTemporal();

        Usuario usuario = new Usuario();
        usuario.setNombre(form.getNombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(temporal));
        usuario.setRol("BARBERO");
        usuario.setDebeCambiarPassword(true);
        usuarioRepository.save(usuario);

        PerfilBarbero perfil = new PerfilBarbero();
        perfil.setUsuario(usuario);
        perfil.setFoto(nombreFoto);
        copiarDatos(perfil, form);
        perfilRepository.save(perfil);

        return temporal;
    }

    @Transactional
    public void actualizar(Integer id, BarberoPerfilForm form, MultipartFile foto) {
        PerfilBarbero perfil = buscar(id);
        perfil.getUsuario().setNombre(form.getNombre().trim());
        copiarDatos(perfil, form);
        if (foto != null && !foto.isEmpty()) {
            perfil.setFoto(archivoService.guardarImagen(foto));
        }
        usuarioRepository.save(perfil.getUsuario());
        perfilRepository.save(perfil);
    }

    @Transactional
    public void cambiarEstado(Integer id) {
        Usuario usuario = buscar(id).getUsuario();
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
    }

    // Devuelve la contraseña temporal generada
    @Transactional
    public String resetearPassword(Integer id) {
        Usuario usuario = buscar(id).getUsuario();
        String temporal = generarPasswordTemporal();
        usuario.setPassword(passwordEncoder.encode(temporal));
        usuario.setDebeCambiarPassword(true);
        usuario.setPasswordTemporalExpira(null);
        usuarioRepository.save(usuario);
        return temporal;
    }

    private void copiarDatos(PerfilBarbero perfil, BarberoPerfilForm form) {
        perfil.setEdad(form.getEdad());
        perfil.setTelefono(form.getTelefono().trim());
        perfil.setAniosExperiencia(form.getAniosExperiencia());
        perfil.setEspecialidad(form.getEspecialidad().trim());
        perfil.setDescripcion(form.getDescripcion().trim());
    }

    private static final String MINUSCULAS = "abcdefghjkmnpqrstuvwxyz";
    private static final String MAYUSCULAS = "ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final String NUMEROS = "23456789";
    private static final String SIMBOLOS = "!@#$%&*?";

    private String generarPasswordTemporal() {
        String todos = MINUSCULAS + MAYUSCULAS + NUMEROS + SIMBOLOS;

        // Un carácter de cada tipo, para cumplir siempre las reglas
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