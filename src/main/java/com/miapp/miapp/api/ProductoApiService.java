package com.miapp.miapp.api;

import com.miapp.miapp.Producto;
import com.miapp.miapp.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoApiService {

    private final ProductoRepository repository;

    public ProductoApiService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<ProductoResponse> listar() {
        return repository.findByActivoTrueOrderByNombreAsc().stream()
                .map(ProductoResponse::desde)
                .toList();
    }

    public ProductoResponse obtener(Integer id) {
        return ProductoResponse.desde(buscarActivo(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String nombre = request.nombre().trim();
        if (repository.existsByNombreIgnoreCaseAndActivoTrue(nombre)) {
            throw new ConflictoException("Ya existe un producto activo llamado '" + nombre + "'");
        }
        Producto producto = new Producto();
        aplicar(producto, request);
        return ProductoResponse.desde(repository.save(producto));
    }

    // PUT reemplaza el recurso completo: si no envías "imagen", queda sin imagen
    @Transactional
    public ProductoResponse actualizar(Integer id, ProductoRequest request) {
        Producto producto = buscarActivo(id);
        String nombre = request.nombre().trim();
        if (repository.existsByNombreIgnoreCaseAndActivoTrueAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya existe otro producto activo llamado '" + nombre + "'");
        }
        aplicar(producto, request);
        return ProductoResponse.desde(repository.save(producto));
    }

    @Transactional
    public void eliminar(Integer id) {
        Producto producto = buscarActivo(id);
        producto.setActivo(false);
        repository.save(producto);
    }

    private Producto buscarActivo(Integer id) {
        return repository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un producto con id " + id));
    }

    private void aplicar(Producto producto, ProductoRequest request) {
        producto.setNombre(request.nombre().trim());
        producto.setPrecio(request.precio());
        producto.setImagen(request.imagen());
    }
}