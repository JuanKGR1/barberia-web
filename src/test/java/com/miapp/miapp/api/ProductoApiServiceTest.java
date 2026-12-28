package com.miapp.miapp.api;

import com.miapp.miapp.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoApiServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoApiService service;

    @Test
    void crear_lanzaConflicto_cuandoElNombreYaExiste() {
        when(repository.existsByNombreIgnoreCaseAndActivoTrue("Cera")).thenReturn(true);
        ProductoRequest request = new ProductoRequest("Cera", new BigDecimal("25000"), null);

        assertThrows(ConflictoException.class, () -> service.crear(request));

        verify(repository, never()).save(any());
    }
}