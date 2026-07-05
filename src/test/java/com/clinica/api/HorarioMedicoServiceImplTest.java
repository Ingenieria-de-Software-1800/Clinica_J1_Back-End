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

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloMedicos.HorarioMedicoModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloMedicos.HorarioMedicoRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Services.ModuloMedicos.HorarioMedicoServiceImpl;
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
    // TEST 1: configurarCuadricula (Éxito con JPA Save)
    // ==========================================
    @Test
    void configurarCuadricula_ConDatosValidos_ConfiguraExitosamente() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();
        MedicoModel medicoMock = new MedicoModel();
        medicoMock.setIdmedico(idMedico);
        
        // Inicializamos la lista para que .clear() no falle
        medicoMock.setHorarios(new ArrayList<>()); 

        HorarioBloqueDTO bloque1 = new HorarioBloqueDTO();
        bloque1.setDiaSemana(1);
        bloque1.setHoraInicio(LocalTime.of(8, 0));
        bloque1.setHoraFin(LocalTime.of(12, 0));

        HorarioBloqueDTO bloque2 = new HorarioBloqueDTO();
        bloque2.setDiaSemana(1);
        bloque2.setHoraInicio(LocalTime.of(14, 0));
        bloque2.setHoraFin(LocalTime.of(18, 0));

        List<HorarioBloqueDTO> bloquesDTO = Arrays.asList(bloque1, bloque2);

        // Usamos el método optimizado findByIdWithHorarios
        when(medicoRepository.findByIdWithHorarios(idMedico)).thenReturn(java.util.Optional.of(medicoMock));
        doNothing().when(validadorHorarios).validarSolapamiento(bloquesDTO);
        
        // 2. Act
        horarioService.configurarCuadricula(idMedico, bloquesDTO);

        // 3. Assert
        verify(medicoRepository, times(1)).findByIdWithHorarios(idMedico);
        verify(validadorHorarios, times(1)).validarSolapamiento(bloquesDTO);
        
        // Verificamos que se guarde el padre en lugar de borrar/insertar directo
        verify(medicoRepository, times(1)).save(medicoMock);
        verify(horarioRepository, never()).deleteByMedico_Idmedico(any());
        verify(horarioRepository, never()).saveAll(any());
        
        // Verificamos que los horarios fueron añadidos a la entidad
        assertEquals(2, medicoMock.getHorarios().size());
    }

    // ==========================================
    // TEST 2: configurarCuadricula (Excepción)
    // ==========================================
    @Test
    void configurarCuadricula_MedicoNoEncontrado_LanzaExcepcion() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();
        List<HorarioBloqueDTO> bloquesDTO = new ArrayList<>();

        // Usamos findByIdWithHorarios
        when(medicoRepository.findByIdWithHorarios(idMedico)).thenReturn(java.util.Optional.empty());

        // 2. Act & 3. Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, 
            () -> horarioService.configurarCuadricula(idMedico, bloquesDTO));
        
        assertEquals("Médico no encontrado.", ex.getMessage());
        
        //Aseguramos que nada intente guardarse
        verify(medicoRepository, never()).save(any());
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

        HorarioMedicoModel horarioBase = new HorarioMedicoModel();
        horarioBase.setDiaSemana(diaSemana);
        horarioBase.setHoraInicio(LocalTime.of(8, 0));
        horarioBase.setHoraFin(LocalTime.of(12, 0));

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
        
        assertEquals(LocalTime.of(8, 0), resultado.get(0).getHoraInicio());
        assertEquals(LocalTime.of(9, 0), resultado.get(0).getHoraFin());
        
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
        
        verify(horarioRepository, times(1)).findByMedico_IdmedicoAndDiaSemana(idMedico, diaSemana);
        verify(citaRepository, never()).findByMedico_IdmedicoAndFecha(any(), any());
    }

    // ==========================================
    // TEST 5: obtenerCuadricula (Con datos -> Retorna cuadrícula completa)
    // ==========================================
    @Test
    void obtenerCuadricula_ConHorariosConfigurados_RetornaListaDeBloques() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();

        HorarioMedicoModel h1 = new HorarioMedicoModel();
        h1.setDiaSemana(1);
        h1.setHoraInicio(LocalTime.of(8, 0));
        h1.setHoraFin(LocalTime.of(12, 0));

        HorarioMedicoModel h2 = new HorarioMedicoModel();
        h2.setDiaSemana(3);
        h2.setHoraInicio(LocalTime.of(14, 0));
        h2.setHoraFin(LocalTime.of(18, 0));

        when(horarioRepository.findByMedico_Idmedico(idMedico))
            .thenReturn(Arrays.asList(h1, h2));

        // 2. Act
        List<HorarioBloqueDTO> resultado = horarioService.obtenerCuadricula(idMedico);

        // 3. Assert
        assertNotNull(resultado, "La cuadrícula no debe ser nula");
        assertEquals(2, resultado.size(), "Deben haber 2 bloques configurados");

        assertEquals(1, resultado.get(0).getDiaSemana());
        assertEquals(LocalTime.of(8, 0), resultado.get(0).getHoraInicio());
        assertEquals(LocalTime.of(12, 0), resultado.get(0).getHoraFin());

        assertEquals(3, resultado.get(1).getDiaSemana());
        assertEquals(LocalTime.of(14, 0), resultado.get(1).getHoraInicio());
        assertEquals(LocalTime.of(18, 0), resultado.get(1).getHoraFin());

        verify(horarioRepository, times(1)).findByMedico_Idmedico(idMedico);
    }

    // ==========================================
    // TEST 6: obtenerCuadricula (Sin horarios -> Retorna lista vacía)
    // ==========================================
    @Test
    void obtenerCuadricula_SinHorarios_RetornaListaVacia() {
        // 1. Arrange
        UUID idMedico = UUID.randomUUID();

        when(horarioRepository.findByMedico_Idmedico(idMedico))
            .thenReturn(Collections.emptyList());

        // 2. Act
        List<HorarioBloqueDTO> resultado = horarioService.obtenerCuadricula(idMedico);

        // 3. Assert
        assertNotNull(resultado, "Incluso sin horarios, la lista no debe ser nula");
        assertTrue(resultado.isEmpty(), "La cuadrícula debe estar vacía");

        verify(horarioRepository, times(1)).findByMedico_Idmedico(idMedico);
    }
}
