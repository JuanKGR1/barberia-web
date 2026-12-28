package com.miapp.miapp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;
    @Mock
    private DisponibilidadRepository disponibilidadRepository;
    @Mock
    private PerfilBarberoRepository perfilRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaService service;

    @Test
    void agendar_rechazaUnaHoraQueYaEstaOcupada() {
        LocalDate manana = LocalDate.now().plusDays(1);

        Usuario cliente = new Usuario();
        cliente.setId(1);
        cliente.setRol("CLIENTE");
        cliente.setActivo(true);

        Usuario usuarioBarbero = new Usuario();
        usuarioBarbero.setActivo(true);
        PerfilBarbero barbero = new PerfilBarbero();
        barbero.setId(7);
        barbero.setUsuario(usuarioBarbero);

        // El barbero trabaja mañana de 9:00 a 12:00
        Disponibilidad disponibilidad = new Disponibilidad();
        disponibilidad.setBarbero(barbero);
        disponibilidad.setFecha(manana);
        disponibilidad.setHoraInicio(LocalTime.of(9, 0));
        disponibilidad.setHoraFin(LocalTime.of(12, 0));

        // Y ya tiene una cita a las 10:00
        Cita ocupada = new Cita();
        ocupada.setHora(LocalTime.of(10, 0));

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(perfilRepository.findById(7)).thenReturn(Optional.of(barbero));
        when(disponibilidadRepository.findByBarberoIdAndFecha(7, manana))
                .thenReturn(Optional.of(disponibilidad));
        when(citaRepository.findByBarberoIdAndFechaAndEstadoOrderByHoraAsc(7, manana, CitaService.AGENDADA))
                .thenReturn(List.of(ocupada));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.agendar(1, 7, manana, LocalTime.of(10, 0)));

        assertTrue(error.getMessage().contains("ya no está disponible"));
        verify(citaRepository, never()).saveAndFlush(any());
    }
}