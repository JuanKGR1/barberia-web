package com.miapp.miapp;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AcercaService {

    private final AcercaRepository repository;
    private final ArchivoService archivoService;

    public AcercaService(AcercaRepository repository, ArchivoService archivoService) {
        this.repository = repository;
        this.archivoService = archivoService;
    }

    // Si todavía no se ha guardado nada, devuelve textos de ejemplo
    public AcercaDe obtener() {
        return repository.findById(1).orElseGet(() -> {
            AcercaDe a = new AcercaDe();
            a.setNombreNegocio("Mi Barbería");
            a.setDescripcion("Aquí irá la descripción de tu barbería.");
            a.setDireccion("Dirección por definir");
            a.setTelefono("Teléfono por definir");
            a.setHorarioAtencion("Horario por definir");
            return a;
        });
    }

    public void guardar(AcercaForm form, MultipartFile logo, boolean quitarLogo) {
        AcercaDe a = obtener();
        a.setNombreNegocio(form.getNombreNegocio().trim());
        a.setEslogan(opcional(form.getEslogan()));
        a.setDescripcion(form.getDescripcion().trim());
        a.setDireccion(form.getDireccion().trim());
        a.setTelefono(form.getTelefono().trim());
        a.setCorreo(opcional(form.getCorreo()));
        a.setHorarioAtencion(form.getHorarioAtencion().trim());
        a.setInstagram(opcional(form.getInstagram()));
        a.setFacebook(opcional(form.getFacebook()));
        a.setTiktok(opcional(form.getTiktok()));
        a.setWhatsapp(opcional(form.getWhatsapp()));

        if (logo != null && !logo.isEmpty()) {
            a.setLogo(archivoService.guardarImagen(logo));
        } else if (quitarLogo) {
            a.setLogo(null);
        }
        repository.save(a);
    }

    // Un campo opcional vacío se guarda como "nada" (null) en la base de datos
    private String opcional(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}