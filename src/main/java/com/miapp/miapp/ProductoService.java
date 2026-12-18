package com.miapp.miapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
// Esta clase valida la imagen, la guarda con un nombre único y registra el producto.
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductoService {

    private static final Map<String, String> TIPOS_PERMITIDOS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final ProductoRepository repository;
    private final Path carpeta;

    public ProductoService(ProductoRepository repository,
                           @Value("${app.uploads.dir}") String uploadsDir) {
        this.repository = repository;
        this.carpeta = Paths.get(uploadsDir).toAbsolutePath();
    }

    public List<Producto> listarActivos() {
        return repository.findByActivoTrueOrderByNombreAsc();
    }

    public void crear(ProductoForm form, MultipartFile imagen) {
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

        Producto producto = new Producto();
        producto.setNombre(form.getNombre().trim());
        producto.setPrecio(form.getPrecio());
        producto.setImagen(nombreArchivo);
        repository.save(producto);
    }

    public void retirar(Integer id) {
        repository.findById(id).ifPresent(producto -> {
            producto.setActivo(false);
            repository.save(producto);
        });
    }
}