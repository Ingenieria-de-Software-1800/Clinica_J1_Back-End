package com.clinica.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.HorarioBloqueDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.HorarioMedicoModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.HorarioMedicoRepository;
import com.clinica.api.Repository.MedicoRepository;
import com.clinica.api.Services.HorarioMedicoServiceImpl;
import com.clinica.api.Utils.ValidadorHorarios;

@ExtendWith(MockitoExtension.class)
class HorarioMedicoServiceImplTest {

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private HorarioMedicoRepository horarioRepository;

    @Mock
    private ValidadorHorarios validadorHorarios;

    @Mock
    private CitaRepository citaRepository;

    @InjectMocks
    private HorarioMedicoServiceImpl horarioService;

    // ==========================================
    // TEST 1: configurarCuadricula (Éxito con void)
    // ==========================================
    @Test
    void configurarCuadricula_ConDatosValidos_ConfiguraExitosamente() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();
        MedicoModel medicoMock = new MedicoModel();
        medicoMock.setIdmedico(idMedico);

        HorarioBloqueDTO bloque1 = new HorarioBloqueDTO();
        bloque1.setDiaSemana(1);
        bloque1.setHoraInicio(LocalTime.of(8, 0));
        bloque1.setHoraFin(LocalTime.of(12, 0));

        HorarioBloqueDTO bloque2 = new HorarioBloqueDTO();
        bloque2.setDiaSemana(1);
        bloque2.setHoraInicio(LocalTime.of(14, 0));
        bloque2.setHoraFin(LocalTime.of(18, 0));

        List<HorarioBloqueDTO> bloquesDTO = Arrays.asList(bloque1, bloque2);

        when(medicoRepository.findById(idMedico)).thenReturn(java.util.Optional.of(medicoMock));
        doNothing().when(validadorHorarios).validarSolapamiento(bloquesDTO); // Método void
        doNothing().when(horarioRepository).deleteByMedico_Idmedico(idMedico); // Método void
        when(horarioRepository.saveAll(any())).thenReturn(new ArrayList<>());

        // 2. Act
        horarioService.configurarCuadricula(idMedico, bloquesDTO);

        // 3. Assert
        verify(medicoRepository, times(1)).findById(idMedico);
        verify(validadorHorarios, times(1)).validarSolapamiento(bloquesDTO);
        verify(horarioRepository, times(1)).deleteByMedico_Idmedico(idMedico);
        verify(horarioRepository, times(1)).saveAll(any());
    }

    // ==========================================
    // TEST 2: configurarCuadricula (Excepción)
    // ==========================================
    @Test
    void configurarCuadricula_MedicoNoEncontrado_LanzaExcepcion() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();
        List<HorarioBloqueDTO> bloquesDTO = new ArrayList<>();

        when(medicoRepository.findById(idMedico)).thenReturn(java.util.Optional.empty());

        // 2. Act & 3. Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, 
            () -> horarioService.configurarCuadricula(idMedico, bloquesDTO));
        
        assertEquals("Médico no encontrado.", ex.getMessage());
        verify(horarioRepository, never()).deleteByMedico_Idmedico(any());
        verify(horarioRepository, never()).saveAll(any());
    }

    // ==========================================
    // TEST 3: obtenerDisponibilidad (Con datos y citas -> División de bloques)
    // ==========================================
    @Test
    void obtenerDisponibilidad_ConDatosYcitas_RetornaDisponibilidadCalculada() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();
        LocalDate fechaObjetivo = LocalDate.of(2026, 7, 1); // Miércoles (DayOfWeek=3)
        int diaSemana = 3;

        // Bloque base del médico: 08:00 a 12:00
        HorarioMedicoModel horarioBase = new HorarioMedicoModel();
        horarioBase.setDiaSemana(diaSemana);
        horarioBase.setHoraInicio(LocalTime.of(8, 0));
        horarioBase.setHoraFin(LocalTime.of(12, 0));

        // Cita existente: 09:00 a 10:00
        CitaModel citaExistente = new CitaModel();
        citaExistente.setHorainicio(LocalTime.of(9, 0));
        citaExistente.setHorafin(LocalTime.of(10, 0));

        when(horarioRepository.findByMedico_IdmedicoAndDiaSemana(idMedico, diaSemana))
            .thenReturn(Arrays.asList(horarioBase));
        when(citaRepository.findByMedico_IdmedicoAndFecha(idMedico, fechaObjetivo))
            .thenReturn(Arrays.asList(citaExistente));

        // 2. Act
        List<HorarioBloqueDTO> resultado = horarioService.obtenerDisponibilidad(idMedico, fechaObjetivo);

        // 3. Assert
        assertNotNull(resultado, "La lista de disponibilidad no debe ser nula");
        assertEquals(2, resultado.size(), "Deberían quedar exactamente 2 bloques libres (antes y después de la cita)");
        
        // Bloque 1: De 08:00 a 09:00
        assertEquals(LocalTime.of(8, 0), resultado.get(0).getHoraInicio());
        assertEquals(LocalTime.of(9, 0), resultado.get(0).getHoraFin());
        
        // Bloque 2: De 10:00 a 12:00
        assertEquals(LocalTime.of(10, 0), resultado.get(1).getHoraInicio());
        assertEquals(LocalTime.of(12, 0), resultado.get(1).getHoraFin());

        verify(horarioRepository, times(1)).findByMedico_IdmedicoAndDiaSemana(idMedico, diaSemana);
        verify(citaRepository, times(1)).findByMedico_IdmedicoAndFecha(idMedico, fechaObjetivo);
    }

    // ==========================================
    // TEST 4: obtenerDisponibilidad (Sin horario -> Retorna Lista Vacía)
    // ==========================================
    @Test
    void obtenerDisponibilidad_SinHorarioConfigurado_RetornaListaVacia() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();
        LocalDate fechaObjetivo = LocalDate.of(2026, 7, 1);
        int diaSemana = 3;

        when(horarioRepository.findByMedico_IdmedicoAndDiaSemana(idMedico, diaSemana))
            .thenReturn(Collections.emptyList());

        // 2. Act
        List<HorarioBloqueDTO> resultado = horarioService.obtenerDisponibilidad(idMedico, fechaObjetivo);

        // 3. Assert
        assertNotNull(resultado, "Incluso sin horario, la lista no debe ser nula");
        assertTrue(resultado.isEmpty(), "La lista de disponibilidad debe estar vacía");
        
        // Verificamos que el método cortó el flujo y no buscó citas innecesarias
        verify(horarioRepository, times(1)).findByMedico_IdmedicoAndDiaSemana(idMedico, diaSemana);
        verify(citaRepository, never()).findByMedico_IdmedicoAndFecha(any(), any());
    }
}