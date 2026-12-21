package com.miapp.miapp.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "CRUD de productos de la barbería")
@ApiResponse(responseCode = "401", description = "No autenticado: faltan credenciales o son incorrectas")
@ApiResponse(responseCode = "403", description = "Tu rol no tiene permiso para esta operación")
public class ProductoApiController {

    private final ProductoApiService service;

    public ProductoApiController(ProductoApiService service) {
        this.service = service;
    }

    @Operation(summary = "Listar los productos activos")
    @ApiResponse(responseCode = "200", description = "Lista de productos (puede estar vacía)")
    @GetMapping
    public List<ProductoResponse> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener un producto por su id")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "400", description = "El id no es un número válido")
    @ApiResponse(responseCode = "404", description = "No existe un producto activo con ese id")
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear un producto (solo ADMIN)")
    @ApiResponse(responseCode = "201", description = "Producto creado; la cabecera Location apunta al nuevo recurso")
    @ApiResponse(responseCode = "400", description = "El JSON no cumple el esquema (validación, tipos o campos desconocidos)")
    @ApiResponse(responseCode = "409", description = "Ya existe un producto activo con ese nombre")
    @ApiResponse(responseCode = "415", description = "El cuerpo debe enviarse como application/json")
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse creado = service.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @Operation(summary = "Reemplazar un producto completo (solo ADMIN)")
    @ApiResponse(responseCode = "200", description = "Producto actualizado")
    @ApiResponse(responseCode = "400", description = "El JSON no cumple el esquema")
    @ApiResponse(responseCode = "404", description = "No existe un producto activo con ese id")
    @ApiResponse(responseCode = "409", description = "Otro producto activo ya usa ese nombre")
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Integer id,
                                       @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Eliminar (retirar) un producto (solo ADMIN)")
    @ApiResponse(responseCode = "204", description = "Producto retirado; no hay cuerpo en la respuesta")
    @ApiResponse(responseCode = "404", description = "No existe un producto activo con ese id")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}