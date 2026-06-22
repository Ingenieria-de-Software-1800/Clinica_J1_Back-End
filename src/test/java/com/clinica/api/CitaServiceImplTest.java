package com.clinica.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.CancelarCitaDTO;
import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.DTO.ReprogramarCitaDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.EstadoCitasModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.EstadoCitasRepository;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Repository.MedicoRepository;
import com.clinica.api.Services.CitaServiceImpl;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock private CitaRepository citaRepository;
    @Mock private ExpedienteRepository expedienteRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private MedicoRepository medicoRepository;
    @Mock private EstadoCitasRepository estadoCitasRepository;

    @InjectMocks 
    private CitaServiceImpl citaService;

    @Test
    void agendarCita_DatosYHorarioValidos_GuardaExitosamente() {
        // Arrange
        CitaDTO dto = new CitaDTO();
        dto.setIdEstudiante(UUID.randomUUID());
        dto.setIdMedico(UUID.randomUUID());
        dto.setIdEstadoCita(UUID.randomUUID());
        dto.setFecha(LocalDate.of(2026, 11, 15));
        dto.setHoraInicio(LocalTime.of(10, 0));
        dto.setHoraFin(LocalTime.of(11, 0));

        when(expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())).thenReturn(true);
        when(citaRepository.existsByMedico_IdmedicoAndFechaAndHoraInicio(dto.getIdMedico(), dto.getFecha(), dto.getHoraInicio())).thenReturn(false);

        when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.of(new EstudiantesModel()));
        when(medicoRepository.findById(dto.getIdMedico())).thenReturn(Optional.of(new MedicoModel()));
        when(estadoCitasRepository.findById(dto.getIdEstadoCita())).thenReturn(Optional.of(new EstadoCitasModel()));
        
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

        when(expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())).thenReturn(true);
        // Simulamos que el horario ya está registrado (Cruce de agenda)
        when(citaRepository.existsByMedico_IdmedicoAndFechaAndHoraInicio(dto.getIdMedico(), dto.getFecha(), dto.getHoraInicio())).thenReturn(true);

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

        // Simulamos que el estudiante NO tiene expediente
        when(expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())).thenReturn(false);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, 
            () -> citaService.agendarCita(dto)
        );

        assertEquals("El estudiante no cuenta con un expediente creado. Debe crear el expediente primero.", exception.getMessage());
        verify(citaRepository, never()).existsByMedico_IdmedicoAndFechaAndHoraInicio(any(), any(), any());
        verify(citaRepository, never()).save(any());
    }

    // HU-10: CancelarCita

    @Test
    void cancelarCita_CitaAgendada_CancelaYRegistraMotivo() {
        UUID idCita = UUID.randomUUID();
        CancelarCitaDTO dto = new CancelarCitaDTO("El paciente no puede asistir");

        CitaModel cita = new CitaModel();
        cita.setIdcita(idCita);
        cita.setEstadoCita(crearEstado("Agendado"));

        when(citaRepository.findById(idCita)).thenReturn(Optional.of(cita));
        when(estadoCitasRepository.findAll()).thenReturn(
                List.of(crearEstado("Agendado"), crearEstado("Cancelada")));
        when(citaRepository.save(any(CitaModel.class))).thenAnswer(i -> i.getArguments()[0]);

        CitaModel resultado = citaService.cancelarCita(idCita, dto);

        assertNotNull(resultado);
        assertEquals("Cancelada", resultado.getEstadoCita().getEstado());
        assertEquals("El paciente no puede asistir", resultado.getMotivoCancelacion());
        assertNotNull(resultado.getFechaCancelacion());
        verify(citaRepository, times(1)).save(any(CitaModel.class));
    }

    @Test
    void cancelarCita_CitaYaCancelada_LanzaIllegalStateException() {
        UUID idCita = UUID.randomUUID();
        CitaModel cita = new CitaModel();
        cita.setIdcita(idCita);
        cita.setEstadoCita(crearEstado("Cancelada"));

        when(citaRepository.findById(idCita)).thenReturn(Optional.of(cita));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> citaService.cancelarCita(idCita, new CancelarCitaDTO("Motivo")));

        assertEquals("La cita ya se encuentra cancelada.", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void cancelarCita_CitaNoExiste_LanzaResourceNotFoundException() {
        UUID idCita = UUID.randomUUID();
        when(citaRepository.findById(idCita)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> citaService.cancelarCita(idCita, new CancelarCitaDTO("Motivo")));
        verify(citaRepository, never()).save(any());
    }

    // ── HU-10: Reprogramar ───────────────────────────────────────────────────

    @Test
    void reprogramarCita_HorarioDisponible_ActualizaExitosamente() {
        UUID idCita   = UUID.randomUUID();
        UUID idMedico = UUID.randomUUID();

        ReprogramarCitaDTO dto = new ReprogramarCitaDTO(
                idMedico, LocalDate.of(2026, 12, 1),
                LocalTime.of(11, 0), LocalTime.of(11, 30), UUID.randomUUID());

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(idMedico);

        CitaModel cita = new CitaModel();
        cita.setIdcita(idCita);
        cita.setEstadoCita(crearEstado("Agendado"));
        cita.setMedico(medico);
        cita.setMotivoCancelacion("previo");

        when(citaRepository.findById(idCita)).thenReturn(Optional.of(cita));
        when(citaRepository.existeConflictoReprogramacionCita(
                idMedico, dto.getNuevaFecha(), dto.getNuevaHoraInicio(), idCita)).thenReturn(false);
        when(medicoRepository.findById(idMedico)).thenReturn(Optional.of(medico));
        when(estadoCitasRepository.findAll()).thenReturn(
                List.of(crearEstado("Agendado"), crearEstado("Reprogramada")));
        when(citaRepository.save(any(CitaModel.class))).thenAnswer(i -> i.getArguments()[0]);

        CitaModel resultado = citaService.reprogramarCita(idCita, dto);

        assertNotNull(resultado);
        assertEquals(LocalDate.of(2026, 12, 1), resultado.getFecha());
        assertEquals(LocalTime.of(11, 0), resultado.getHorainicio());
        assertNull(resultado.getMotivoCancelacion());
        assertNull(resultado.getFechaCancelacion());
        verify(citaRepository, times(1)).save(any(CitaModel.class));
    }

    @Test
    void reprogramarCita_HorarioOcupado_LanzaIllegalStateException() {
        UUID idCita   = UUID.randomUUID();
        UUID idMedico = UUID.randomUUID();

        ReprogramarCitaDTO dto = new ReprogramarCitaDTO(
                idMedico, LocalDate.of(2026, 12, 1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), UUID.randomUUID());

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(idMedico);

        CitaModel cita = new CitaModel();
        cita.setIdcita(idCita);
        cita.setEstadoCita(crearEstado("Agendado"));
        cita.setMedico(medico);

        when(citaRepository.findById(idCita)).thenReturn(Optional.of(cita));
        when(citaRepository.existeConflictoReprogramacionCita(
                idMedico, dto.getNuevaFecha(), dto.getNuevaHoraInicio(), idCita)).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> citaService.reprogramarCita(idCita, dto));

        assertEquals("El nuevo horario propuesto no está disponible para este profesional.", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void reprogramarCita_CitaCancelada_LanzaIllegalStateException() {
        UUID idCita = UUID.randomUUID();
        UUID idMedico = UUID.randomUUID();

        ReprogramarCitaDTO dto = new ReprogramarCitaDTO(
                idMedico, LocalDate.of(2026, 12, 1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), UUID.randomUUID());

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(idMedico);

        CitaModel cita = new CitaModel();
        cita.setIdcita(idCita);
        cita.setEstadoCita(crearEstado("Cancelada"));
        cita.setMedico(medico);

        when(citaRepository.findById(idCita)).thenReturn(Optional.of(cita));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> citaService.reprogramarCita(idCita, dto));

        assertEquals("No se puede reprogramar una cita cancelada.", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void reprogramarCita_CitaNoExiste_LanzaResourceNotFoundException() {
        UUID idCita = UUID.randomUUID();
        ReprogramarCitaDTO dto = new ReprogramarCitaDTO(
                UUID.randomUUID(), LocalDate.of(2026, 12, 1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), UUID.randomUUID());

        when(citaRepository.findById(idCita)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> citaService.reprogramarCita(idCita, dto));
        verify(citaRepository, never()).save(any());
    }

    private EstadoCitasModel crearEstado(String estado) {
        EstadoCitasModel e = new EstadoCitasModel();
        e.setEstado(estado);
        return e;
    }
}
