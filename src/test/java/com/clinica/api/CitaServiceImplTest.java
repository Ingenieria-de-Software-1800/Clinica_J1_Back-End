package com.clinica.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloCitas.CitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloCitas.EstadoCitasRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Services.ModuloCitas.CitaServiceImpl;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock private CitaRepository citaRepository;
    @Mock private ExpedienteRepository expedienteRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private MedicoRepository medicoRepository;
    @Mock private EstadoCitasRepository estadoCitasRepository;

    @InjectMocks 
    private CitaServiceImpl citaService;

    // ==========================================
    // PRUEBAS DE AGENDAR CITA
    // ==========================================

    @Test
    void agendarCita_DatosYHorarioValidos_GuardaExitosamente() {
        // Arrange
        CitaDTO dto = new CitaDTO();
        dto.setIdEstudiante(UUID.randomUUID());
        dto.setIdMedico(UUID.randomUUID());
        dto.setFecha(LocalDate.of(2026, 11, 15));
        dto.setHoraInicio(LocalTime.of(10, 0));
        dto.setHoraFin(LocalTime.of(11, 0));

        EstadoCitasModel estadoAgendado = new EstadoCitasModel();
        estadoAgendado.setEstado("Agendado");

        // Usamos lenient() en todos los mocks de lectura para que no importe el orden en el Service
        lenient().when(estadoCitasRepository.findByEstadoIgnoreCase(anyString())).thenReturn(Optional.of(estadoAgendado));
        lenient().when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.of(new EstudiantesModel()));
        lenient().when(medicoRepository.findById(dto.getIdMedico())).thenReturn(Optional.of(new MedicoModel()));
        lenient().when(expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())).thenReturn(true);
        lenient().when(citaRepository.existsByMedico_IdmedicoAndFechaAndHorainicio(dto.getIdMedico(), dto.getFecha(), dto.getHoraInicio())).thenReturn(false);
        
        when(citaRepository.save(any(CitaModel.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CitaModel resultado = citaService.agendarCita(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals(LocalTime.of(10, 0), resultado.getHorainicio());
        verify(citaRepository, times(1)).save(any(CitaModel.class));
    }

    @Test
    void agendarCita_HorarioOcupado_LanzaIllegalStateException() {
        // Arrange
        CitaDTO dto = new CitaDTO();
        dto.setIdEstudiante(UUID.randomUUID());
        dto.setIdMedico(UUID.randomUUID());
        dto.setFecha(LocalDate.now());
        dto.setHoraInicio(LocalTime.of(9, 0));

        EstadoCitasModel estadoAgendado = new EstadoCitasModel();
        estadoAgendado.setEstado("Agendado");

        // Blindamos la prueba cubriendo todas las dependencias
        lenient().when(estadoCitasRepository.findByEstadoIgnoreCase(anyString())).thenReturn(Optional.of(estadoAgendado));
        lenient().when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.of(new EstudiantesModel()));
        lenient().when(medicoRepository.findById(dto.getIdMedico())).thenReturn(Optional.of(new MedicoModel()));
        lenient().when(expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())).thenReturn(true);
        
        // Simular que el horario SÍ está ocupado
        when(citaRepository.existsByMedico_IdmedicoAndFechaAndHorainicio(dto.getIdMedico(), dto.getFecha(), dto.getHoraInicio())).thenReturn(true);

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class, 
            () -> citaService.agendarCita(dto)
        );

        assertEquals("Horario no disponible para este profesional", exception.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCita_SinExpediente_LanzaIllegalArgumentException() {
        // Arrange
        CitaDTO dto = new CitaDTO();
        dto.setIdEstudiante(UUID.randomUUID());
        dto.setIdMedico(UUID.randomUUID());

        EstadoCitasModel estadoAgendado = new EstadoCitasModel();
        estadoAgendado.setEstado("Agendado");

        // Blindamos la prueba cubriendo todas las dependencias
        lenient().when(estadoCitasRepository.findByEstadoIgnoreCase(anyString())).thenReturn(Optional.of(estadoAgendado));
        lenient().when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.of(new EstudiantesModel()));
        lenient().when(medicoRepository.findById(dto.getIdMedico())).thenReturn(Optional.of(new MedicoModel()));
        
        // Simular que NO tiene expediente
        when(expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())).thenReturn(false);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, 
            () -> citaService.agendarCita(dto)
        );

        assertEquals("El estudiante no cuenta con un expediente creado. Debe crear el expediente primero.", exception.getMessage());
        verify(citaRepository, never()).save(any());
    }

    // ==========================================
    // PRUEBAS DE AGENDA DIARIA
    // ==========================================

    @Test
    void obtenerAgendaDiaria_MedicoConCitas_RetornaListaOrdenadaYTransformada() {
        // Arrange
        UUID idMedico = UUID.randomUUID();
        LocalDate hoy = LocalDate.now();

        com.clinica.api.Models.ModuloUsuarios.PersonaModel persona = new com.clinica.api.Models.ModuloUsuarios.PersonaModel();
        persona.setPrimerNombre("Carlos");
        persona.setPrimerApellido("Martinez");

        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setPersona(persona);
        estudiante.setNoCuenta("20201001111");

        EstadoCitasModel estado = new EstadoCitasModel();
        estado.setEstado("Agendada");

        CitaModel citaMock = new CitaModel();
        citaMock.setIdcita(UUID.randomUUID());
        citaMock.setHorainicio(LocalTime.of(8, 0));
        citaMock.setHorafin(LocalTime.of(9, 0));
        citaMock.setEstudiante(estudiante);
        citaMock.setEstadoCita(estado);

        when(medicoRepository.existsById(idMedico)).thenReturn(true);
        when(citaRepository.findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(idMedico, hoy))
            .thenReturn(java.util.List.of(citaMock));

        // Act
        java.util.List<com.clinica.api.DTO.ModuloMedicos.AgendaDiariaDTO> resultado = citaService.obtenerAgendaDiaria(idMedico, hoy);

        // Assert
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals(LocalTime.of(8, 0), resultado.get(0).getHoraInicio());
        assertEquals("Carlos Martinez", resultado.get(0).getNombrePaciente());
        assertEquals("20201001111", resultado.get(0).getNumeroCuenta());
        
        verify(citaRepository, times(1)).findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(idMedico, hoy);
    }

    @Test
    void obtenerAgendaDiaria_MedicoSinCitas_RetornaListaVacia() {
        // Arrange
        UUID idMedico = UUID.randomUUID();
        LocalDate hoy = LocalDate.now();

        when(medicoRepository.existsById(idMedico)).thenReturn(true);
        when(citaRepository.findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(idMedico, hoy))
            .thenReturn(java.util.Collections.emptyList());

        // Act
        java.util.List<com.clinica.api.DTO.ModuloMedicos.AgendaDiariaDTO> resultado = citaService.obtenerAgendaDiaria(idMedico, hoy);

        // Assert
        assertTrue(resultado.isEmpty(), "La agenda debe estar vacía para este día");
        verify(citaRepository, times(1)).findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(idMedico, hoy);
    }

    @Test
    void obtenerAgendaDiaria_MedicoNoExiste_LanzaException() {
        // Arrange
        UUID idMedico = UUID.randomUUID();
        LocalDate hoy = LocalDate.now();

        when(medicoRepository.existsById(idMedico)).thenReturn(false);

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> citaService.obtenerAgendaDiaria(idMedico, hoy)
        );

        assertEquals("El identificador del médico no es válido.", excepcion.getMessage());
        verify(citaRepository, never()).findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(any(), any());
    }

    // ==========================================
    // PRUEBAS DE CANCELACIÓN DE CITAS (HU)
    // ==========================================

    @Test
    void cancelarCita_DatosValidos_CambiaEstadoYRegistraMotivo() {
        // Arrange
        UUID idCita = UUID.randomUUID();
        com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO dto = new com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO();
        dto.setMotivo("El estudiante tiene un cruce de examen a esa hora.");

        EstadoCitasModel estadoActual = new EstadoCitasModel();
        estadoActual.setEstado("Agendado");

        CitaModel citaMock = new CitaModel();
        citaMock.setIdcita(idCita);
        citaMock.setEstadoCita(estadoActual);

        EstadoCitasModel estadoCancelado = new EstadoCitasModel();
        estadoCancelado.setEstado("Cancelada");

        when(citaRepository.findById(idCita)).thenReturn(Optional.of(citaMock));
        when(estadoCitasRepository.findByEstadoIgnoreCase("Cancelada")).thenReturn(Optional.of(estadoCancelado));
        when(citaRepository.save(any(CitaModel.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CitaModel resultado = citaService.cancelarCita(idCita, dto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Cancelada", resultado.getEstadoCita().getEstado());
        assertEquals("El estudiante tiene un cruce de examen a esa hora.", resultado.getMotivocancelacion());
        verify(citaRepository, times(1)).save(any(CitaModel.class));
    }

    @Test
    void cancelarCita_CitaYaCancelada_LanzaIllegalStateException() {
        // Arrange
        UUID idCita = UUID.randomUUID();
        com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO dto = new com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO();
        dto.setMotivo("Re-cancelación");

        EstadoCitasModel estadoCancelado = new EstadoCitasModel();
        estadoCancelado.setEstado("Cancelada");

        CitaModel citaMock = new CitaModel();
        citaMock.setIdcita(idCita);
        citaMock.setEstadoCita(estadoCancelado); // Ya está cancelada internamente

        when(citaRepository.findById(idCita)).thenReturn(Optional.of(citaMock));

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class, 
            () -> citaService.cancelarCita(idCita, dto)
        );

        assertEquals("La cita ya se encuentra cancelada en el sistema.", exception.getMessage());
        verify(citaRepository, never()).save(any(CitaModel.class));
    }

    @Test
    void cancelarCita_CitaNoExiste_LanzaIllegalArgumentException() {
        // Arrange
        UUID idCita = UUID.randomUUID();
        com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO dto = new com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO();
        dto.setMotivo("Cita fantasma");

        when(citaRepository.findById(idCita)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, 
            () -> citaService.cancelarCita(idCita, dto)
        );

        // CORRECCIÓN: "especificada" en lugar de "indicada"
        assertEquals("La cita médica especificada no existe.", exception.getMessage());
        verify(citaRepository, never()).save(any(CitaModel.class));
    }

    // ==========================================
    // PRUEBAS DE "MIS CITAS" (HU-37)
    // ==========================================

    @Test
    void obtenerCitasPorExpediente_ExpedienteNoExiste_LanzaResourceNotFound() {
        UUID idExpediente = UUID.randomUUID();
        when(expedienteRepository.findById(idExpediente)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> citaService.obtenerCitasPorExpediente(idExpediente));

        verify(citaRepository, never())
                .findByEstudiante_IdestudianteAndFechaGreaterThanEqualOrderByFechaAscHorainicioAsc(any(), any());
    }

    @Test
    void obtenerCitasPorExpediente_ConCitas_RetornaListaOrdenadaYTransformada() {
        UUID idExpediente = UUID.randomUUID();
        UUID idEstudiante = UUID.randomUUID();

        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(idEstudiante);

        ExpedienteModel expedienteMock = new ExpedienteModel();
        expedienteMock.setEstudiante(estudianteMock);

        EstadoCitasModel estado = new EstadoCitasModel();
        estado.setEstado("Confirmada");

        CitaModel cita1 = new CitaModel();
        cita1.setIdcita(UUID.randomUUID());
        cita1.setFecha(LocalDate.of(2026, 8, 1));
        cita1.setHorainicio(LocalTime.of(9, 0));
        cita1.setEstadoCita(estado);

        // Cita con estado nulo: debe mapear a "Sin estado", sin explotar
        CitaModel cita2 = new CitaModel();
        cita2.setIdcita(UUID.randomUUID());
        cita2.setFecha(LocalDate.of(2026, 8, 10));
        cita2.setHorainicio(LocalTime.of(14, 0));
        cita2.setEstadoCita(null);

        when(expedienteRepository.findById(idExpediente)).thenReturn(Optional.of(expedienteMock));
        when(citaRepository.findByEstudiante_IdestudianteAndFechaGreaterThanEqualOrderByFechaAscHorainicioAsc(
                eq(idEstudiante), any(LocalDate.class)))
                .thenReturn(List.of(cita1, cita2));

        List<CitaResponseDTO> resultado = citaService.obtenerCitasPorExpediente(idExpediente);

        assertEquals(2, resultado.size());
        assertEquals(LocalDate.of(2026, 8, 1), resultado.get(0).getFecha());
        assertEquals("Confirmada", resultado.get(0).getEstado());
        assertEquals("Sin estado", resultado.get(1).getEstado());
        verify(expedienteRepository, times(1)).findById(idExpediente);
    }

    @Test
    void obtenerCitasPorExpediente_SinCitas_RetornaListaVacia() {
        UUID idExpediente = UUID.randomUUID();
        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(UUID.randomUUID());
        ExpedienteModel expedienteMock = new ExpedienteModel();
        expedienteMock.setEstudiante(estudianteMock);

        when(expedienteRepository.findById(idExpediente)).thenReturn(Optional.of(expedienteMock));
        when(citaRepository.findByEstudiante_IdestudianteAndFechaGreaterThanEqualOrderByFechaAscHorainicioAsc(
                any(), any(LocalDate.class)))
                .thenReturn(java.util.Collections.emptyList());

        List<CitaResponseDTO> resultado = citaService.obtenerCitasPorExpediente(idExpediente);

        assertTrue(resultado.isEmpty());
    }
}