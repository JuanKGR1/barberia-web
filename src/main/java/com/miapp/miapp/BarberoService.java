package com.miapp.miapp;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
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

    private String generarPasswordTemporal() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(CARACTERES.charAt(random.nextInt(CARACTERES.length())));
        }
        return sb.toString();
    }
}