package com.miapp.miapp;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class GaleriaService {

    public static final int MAXIMO = 10;

    private final FotoGaleriaRepository repository;
    private final ArchivoService archivoService;

    public GaleriaService(FotoGaleriaRepository repository, ArchivoService archivoService) {
        this.repository = repository;
        this.archivoService = archivoService;
    }

    public List<FotoGaleria> listar() {
        return repository.findAllByOrderByIdAsc();
    }

    public void agregar(MultipartFile foto, String descripcion) {
        if (repository.count() >= MAXIMO) {
            throw new IllegalArgumentException("Ya tienes " + MAXIMO
                    + " fotos. Elimina alguna para poder agregar otra");
        }
        String texto = (descripcion == null || descripcion.isBlank()) ? null : descripcion.trim();
        if (texto != null && texto.length() > 150) {
            throw new IllegalArgumentException("La descripción puede tener como máximo 150 caracteres");
        }

        String archivo = archivoService.guardarImagen(foto);

        FotoGaleria f = new FotoGaleria();
        f.setImagen(archivo);
        f.setDescripcion(texto);
        repository.save(f);
    }

    public void eliminar(Integer id) {
        repository.deleteById(id);
    }
}