package com.miapp.miapp.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProductoApiControllerTest {

    @Mock
    private ProductoApiService service;

    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProductoApiController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void crear_devuelve400_cuandoElJsonNoCumpleElEsquema() throws Exception {
        String jsonInvalido = """
                {"nombre": "", "precio": -5, "imagen": "archivo.pdf"}
                """;

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Error de validación"))
                .andExpect(jsonPath("$.errores").isNotEmpty());

        verifyNoInteractions(service);
    }

    @Test
    void obtener_devuelve404_cuandoElProductoNoExiste() throws Exception {
        when(service.obtener(9999))
                .thenThrow(new RecursoNoEncontradoException("No existe un producto con id 9999"));

        mockMvc.perform(get("/api/productos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
                .andExpect(jsonPath("$.detail").value("No existe un producto con id 9999"));
    }
}