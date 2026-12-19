package com.miapp.miapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Service
public class ArchivoService {

    private static final Map<String, String> TIPOS_PERMITIDOS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path carpeta;

    public ArchivoService(@Value("${app.uploads.dir}") String uploadsDir) {
        this.carpeta = Paths.get(uploadsDir).toAbsolutePath();
    }

    public String guardarImagen(MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar una imagen");
        }
        String extension = TIPOS_PERMITIDOS.get(imagen.getContentType());
        if (extension == null) {
            throw new IllegalArgumentException("La imagen debe ser JPG, PNG o WEBP");
        }

        String nombreArchivo = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(carpeta);
            Files.copy(imagen.getInputStream(), carpeta.resolve(nombreArchivo));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen", e);
        }
        return nombreArchivo;
    }
}