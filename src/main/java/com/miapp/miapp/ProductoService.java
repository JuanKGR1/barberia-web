package com.miapp.miapp;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository repository;
    private final ArchivoService archivoService;

    public ProductoService(ProductoRepository repository, ArchivoService archivoService) {
        this.repository = repository;
        this.archivoService = archivoService;
    }

    public List<Producto> listarActivos() {
        return repository.findByActivoTrueOrderByNombreAsc();
    }

    public void crear(ProductoForm form, MultipartFile imagen) {
        String nombreArchivo = archivoService.guardarImagen(imagen);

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