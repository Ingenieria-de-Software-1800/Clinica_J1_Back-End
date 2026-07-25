package com.clinica.api;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloExpedientes.AlertaSeguimientoResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Mappers.ModuloExpedientes.SeguimientoMapper;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.SeguimientoAtencionModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloExpedientes.SeguimientoAtencionRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Services.ModuloExpedientes.AlertaSeguimientoServiceImpl;

@ExtendWith(MockitoExtension.class)
class AlertaSeguimientoServiceImplTest {

    @Mock
    private ConsultaRepository consultaRepository;
    @Mock
    private CitaRepository citaRepository;
    @Mock
    private SeguimientoAtencionRepository seguimientoAtencionRepository;
    @Mock
    private MedicoRepository medicoRepository;
    @Mock
    private SeguimientoMapper seguimientoMapper;

    @InjectMocks
    private AlertaSeguimientoServiceImpl alertaSeguimientoService;

    private static final String CORREO_MEDICO = "medico@unah.hn";
    private UUID idMedico;
    private MedicoModel medico;

    @BeforeEach
    void setUp() {
        idMedico = UUID.randomUUID();
        medico = new MedicoModel();
        medico.setIdmedico(idMedico);

        // La resolución del médico autenticado se usa en casi todos los tests.
        lenient().when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(CORREO_MEDICO))
            .thenReturn(Optional.of(medico));
    }

    // =========================================================================
    // AC1 + AC2: obtenerAlertasActivas()
    // =========================================================================

    @Test
    void obtenerAlertasActivas_Exito_FiltraPorMedicoYCalculaDiasDeAtraso() {
        // Arrange
        UUID idConsulta = UUID.randomUUID();
        LocalDate fechaProximaVencida = LocalDate.now().minusDays(7);

        ConsultaModel consultaVencida = new ConsultaModel();
        consultaVencida.setIdConsultas(idConsulta);
        consultaVencida.setRequireSeguimiento(true);
        consultaVencida.setFechaSeguimiento(fechaProximaVencida);
        consultaVencida.setDiagnostico("Control de presion arterial");

        UUID idConsultaVencida = consultaVencida.getIdConsultas();

        when(consultaRepository
                .findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(
                        any(LocalDate.class), eq(idMedico)))
            .thenReturn(List.of(consultaVencida));

        // No tiene cita nueva válida y no ha sido atendida -> sigue siendo alerta.
        when(citaRepository.existsByConsultaOrigen_IdConsultasAndEstadoCita_EstadoNot(idConsultaVencida, "Cancelada"))
            .thenReturn(false);
        when(seguimientoAtencionRepository.existsByConsultaOrigen_IdConsultas(idConsultaVencida))
            .thenReturn(false);

        when(seguimientoMapper.obtenerIdEstudiante(consultaVencida)).thenReturn(UUID.randomUUID());
        when(seguimientoMapper.obtenerNombrePaciente(consultaVencida)).thenReturn("Maria Lopez");
        when(seguimientoMapper.obtenerNumeroCuenta(consultaVencida)).thenReturn("20191002020");
        when(seguimientoMapper.obtenerIdMedico(consultaVencida)).thenReturn(idMedico);
        when(seguimientoMapper.obtenerNombreMedico(consultaVencida)).thenReturn("Carlos Rivera");

        // Act
        List<AlertaSeguimientoResponseDTO> resultado =
            alertaSeguimientoService.obtenerAlertasActivas(CORREO_MEDICO);

        // Assert
        assertEquals(1, resultado.size());
        AlertaSeguimientoResponseDTO alerta = resultado.get(0);

        // AC2: nombre completo del paciente + dias de atraso respecto a fecha_proxima
        assertEquals("Maria Lopez", alerta.getNombrePaciente());
        assertEquals(fechaProximaVencida, alerta.getFechaProxima());
        assertEquals(7, alerta.getDiasAtraso());

        // Se consultó filtrando por el médico autenticado, no globalmente
        verify(consultaRepository)
            .findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(
                    any(LocalDate.class), eq(idMedico));
    }

    @Test
    void obtenerAlertasActivas_SinVencidos_RetornaListaVacia() {
        when(consultaRepository
                .findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(
                        any(LocalDate.class), eq(idMedico)))
            .thenReturn(Collections.emptyList());

        List<AlertaSeguimientoResponseDTO> resultado =
            alertaSeguimientoService.obtenerAlertasActivas(CORREO_MEDICO);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void obtenerAlertasActivas_CandidatoConCitaNuevaValida_NoGeneraAlerta() {
        // Arrange: un candidato vencido, pero el paciente YA registró una cita válida.
        UUID idConsulta = UUID.randomUUID();

        ConsultaModel candidata = new ConsultaModel();
        candidata.setIdConsultas(idConsulta);
        candidata.setRequireSeguimiento(true);
        candidata.setFechaSeguimiento(LocalDate.now().minusDays(2));

        when(consultaRepository
                .findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(
                        any(LocalDate.class), eq(idMedico)))
            .thenReturn(List.of(candidata));

        // Tiene una cita nueva no cancelada -> se descarta como alerta.
        when(citaRepository.existsByConsultaOrigen_IdConsultasAndEstadoCita_EstadoNot(idConsulta, "Cancelada"))
            .thenReturn(true);

        // Act
        List<AlertaSeguimientoResponseDTO> resultado =
            alertaSeguimientoService.obtenerAlertasActivas(CORREO_MEDICO);

        // Assert
        assertTrue(resultado.isEmpty());
    }

    @Test
    void obtenerAlertasActivas_MedicoNoExiste_LanzaResourceNotFound() {
        when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional("fantasma@unah.hn"))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
            () -> alertaSeguimientoService.obtenerAlertasActivas("fantasma@unah.hn"));

        verify(consultaRepository, never())
            .findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(
                    any(), any());
    }

    // =========================================================================
    // AC3: marcarAlertaComoAtendida()
    // =========================================================================

    @Test
    void marcarAlertaComoAtendida_Exito_PersisteAtencionYPreservaHistorial() {
        // Arrange
        UUID idConsulta = UUID.randomUUID();

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);
        consulta.setEstadoSeguimiento("PENDIENTE");
        consulta.setFechaSeguimiento(LocalDate.now().minusDays(3));
        consulta.setDiagnostico("Diagnostico original");

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        when(seguimientoMapper.obtenerIdMedico(consulta)).thenReturn(idMedico);
        when(seguimientoAtencionRepository.existsByConsultaOrigen_IdConsultas(idConsulta)).thenReturn(false);

        // Act
        alertaSeguimientoService.marcarAlertaComoAtendida(idConsulta, CORREO_MEDICO, "Contactado por telefono");

        // Assert: se guarda un registro de atención con médico, fecha y observación
        ArgumentCaptor<SeguimientoAtencionModel> captor =
            ArgumentCaptor.forClass(SeguimientoAtencionModel.class);
        verify(seguimientoAtencionRepository, times(1)).save(captor.capture());

        SeguimientoAtencionModel guardada = captor.getValue();
        assertEquals(consulta, guardada.getConsultaOrigen());
        assertEquals(medico, guardada.getMedicoAtendio());
        assertEquals("Contactado por telefono", guardada.getObservacion());
        assertNotNull(guardada.getFechaAtencion());

        // El histórico del seguimiento en la consulta NO se modifica
        assertEquals("PENDIENTE", consulta.getEstadoSeguimiento());
        assertEquals("Diagnostico original", consulta.getDiagnostico());
    }

    @Test
    void marcarAlertaComoAtendida_ConsultaNoExiste_LanzaResourceNotFound() {
        UUID idConsulta = UUID.randomUUID();
        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
            () -> alertaSeguimientoService.marcarAlertaComoAtendida(idConsulta, CORREO_MEDICO, null));

        verify(seguimientoAtencionRepository, never()).save(any());
    }

    @Test
    void marcarAlertaComoAtendida_AlertaDeOtroMedico_LanzaResourceNotFound() {
        // Arrange: la consulta pertenece a OTRO médico
        UUID idConsulta = UUID.randomUUID();
        UUID idOtroMedico = UUID.randomUUID();

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        when(seguimientoMapper.obtenerIdMedico(consulta)).thenReturn(idOtroMedico);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
            () -> alertaSeguimientoService.marcarAlertaComoAtendida(idConsulta, CORREO_MEDICO, null));

        verify(seguimientoAtencionRepository, never()).save(any());
    }

    @Test
    void marcarAlertaComoAtendida_YaAtendida_EsIdempotenteYNoGuardaDeNuevo() {
        // Arrange
        UUID idConsulta = UUID.randomUUID();

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        when(seguimientoMapper.obtenerIdMedico(consulta)).thenReturn(idMedico);
        when(seguimientoAtencionRepository.existsByConsultaOrigen_IdConsultas(idConsulta)).thenReturn(true);

        // Act
        alertaSeguimientoService.marcarAlertaComoAtendida(idConsulta, CORREO_MEDICO, null);

        // Assert: no se crea un segundo registro
        verify(seguimientoAtencionRepository, never()).save(any());
    }
}