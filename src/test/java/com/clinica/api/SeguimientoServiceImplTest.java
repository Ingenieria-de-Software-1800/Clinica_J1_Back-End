package com.clinica.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloExpedientes.AgendarSeguimientoRequestDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Mappers.ModuloExpedientes.SeguimientoMapper;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloCitas.EstadoCitasRepository;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Services.ModuloExpedientes.SeguimientoServiceImpl;

@ExtendWith(MockitoExtension.class)
class SeguimientoServiceImplTest {

    @Mock
    private ConsultaRepository consultaRepository;
    @Mock
    private CitaRepository citaRepository;
    @Mock
    private EstadoCitasRepository estadoCitasRepository;
    @Mock
    private SeguimientoMapper seguimientoMapper;

    @InjectMocks
    private SeguimientoServiceImpl seguimientoService;

    // =========================================================================
    // TESTS PARA: obtenerSeguimientosPendientes()
    // =========================================================================

    @Test
    void obtenerSeguimientosPendientes_Exito_RetornaListaMapeada() {
        // 1. Arrange: Preparar toda la jerarquía de objetos para la Consulta
        PersonaModel personaPaciente = new PersonaModel();
        personaPaciente.setPrimerNombre("Juan");
        personaPaciente.setPrimerApellido("Perez");

        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setIdestudiante(UUID.randomUUID());
        estudiante.setNoCuenta("20201001001");
        estudiante.setPersona(personaPaciente);

        ExpedienteModel expediente = new ExpedienteModel();
        expediente.setEstudiante(estudiante);

        PersonaModel personaMedico = new PersonaModel();
        personaMedico.setPrimerNombre("Dr. House");
        personaMedico.setPrimerApellido("Diagnostico");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(personaMedico);

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());
        medico.setEmpleado(empleado);

        CitaModel citaOrigen = new CitaModel();
        citaOrigen.setMedico(medico);

        ConsultaModel consultaMock = new ConsultaModel();
        consultaMock.setIdConsultas(UUID.randomUUID());
        consultaMock.setExpediente(expediente);
        consultaMock.setCita(citaOrigen);
        consultaMock.setFechaSeguimiento(LocalDate.now().plusDays(7));
        consultaMock.setDiagnostico("Infección viral moderada");
        consultaMock.setEstadoSeguimiento("PENDIENTE");

        when(consultaRepository.findByRequireSeguimientoTrueAndEstadoSeguimientoOrderByFechaSeguimientoAsc("PENDIENTE"))
            .thenReturn(List.of(consultaMock));

        when(seguimientoMapper.obtenerIdEstudiante(consultaMock)).thenReturn(estudiante.getIdestudiante());
        when(seguimientoMapper.obtenerNombrePaciente(consultaMock)).thenReturn("Juan Perez");
        when(seguimientoMapper.obtenerNumeroCuenta(consultaMock)).thenReturn("20201001001");
        when(seguimientoMapper.obtenerIdMedico(consultaMock)).thenReturn(medico.getIdmedico());
        when(seguimientoMapper.obtenerNombreMedico(consultaMock)).thenReturn("Dr. House Diagnostico");

        // 2. Act
        List<SeguimientoResponseDTO> resultado = seguimientoService.obtenerSeguimientosPendientes();

        // 3. Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Juan Perez", resultado.get(0).getNombrePaciente());
        assertEquals("Dr. House Diagnostico", resultado.get(0).getNombreMedico());
        assertEquals("20201001001", resultado.get(0).getNumeroCuentaString());
        assertEquals(consultaMock.getIdConsultas(), resultado.get(0).getIdConsultaOrigen());
    }

    @Test
    void obtenerSeguimientosPendientes_SinResultados_RetornaListaVacia() {
        // Arrange
        when(consultaRepository.findByRequireSeguimientoTrueAndEstadoSeguimientoOrderByFechaSeguimientoAsc("PENDIENTE"))
            .thenReturn(Collections.emptyList());

        // Act
        List<SeguimientoResponseDTO> resultado = seguimientoService.obtenerSeguimientosPendientes();

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    // =========================================================================
    // TESTS PARA: agendarCitaDeSeguimiento()
    // =========================================================================

    @Test
    void agendarCitaDeSeguimiento_Exito_RetornaNuevoUUIDYCambiaEstado() {
        // Arrange
        UUID idConsultaOrigen = UUID.randomUUID();
        UUID idNuevaCita = UUID.randomUUID();
        
        AgendarSeguimientoRequestDTO dto = new AgendarSeguimientoRequestDTO();
        dto.setIdConsultaOrigen(idConsultaOrigen);
        dto.setFecha(LocalDate.now().plusDays(5));
        dto.setHoraInicio(LocalTime.of(14, 0));
        dto.setHoraFin(LocalTime.of(14, 30));

        // Datos del modelo origen
        ExpedienteModel expediente = new ExpedienteModel();
        expediente.setEstudiante(new EstudiantesModel());

        CitaModel citaOrigen = new CitaModel();
        citaOrigen.setMedico(new MedicoModel());

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsultaOrigen);
        consulta.setEstadoSeguimiento("PENDIENTE");
        consulta.setExpediente(expediente);
        consulta.setCita(citaOrigen);

        EstadoCitasModel estadoAgendado = new EstadoCitasModel();
        estadoAgendado.setEstado("Agendado");

        CitaModel nuevaCitaGuardada = new CitaModel();
        nuevaCitaGuardada.setIdcita(idNuevaCita);

        when(consultaRepository.findById(idConsultaOrigen)).thenReturn(Optional.of(consulta));
        when(estadoCitasRepository.findByEstadoIgnoreCase("Agendado")).thenReturn(Optional.of(estadoAgendado));
        when(citaRepository.save(any(CitaModel.class))).thenReturn(nuevaCitaGuardada);

        // Act
        UUID resultado = seguimientoService.agendarCitaDeSeguimiento(dto);

        // Assert
        assertEquals(idNuevaCita, resultado);
        // CORREGIDO: "Agendado" con la A mayúscula, igual que lo que escribe el servicio
        assertEquals("Agendado", consulta.getEstadoSeguimiento()); 
        
        // Verificamos que se guarden en cascada la cita y la consulta
        verify(citaRepository, times(1)).save(any(CitaModel.class));
        verify(consultaRepository, times(1)).save(consulta);
    }

    @Test
    void agendarCitaDeSeguimiento_ConsultaNoExiste_LanzaResourceNotFoundException() {
        // Arrange
        AgendarSeguimientoRequestDTO dto = new AgendarSeguimientoRequestDTO();
        dto.setIdConsultaOrigen(UUID.randomUUID());

        when(consultaRepository.findById(dto.getIdConsultaOrigen())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException excepcion = assertThrows(
            ResourceNotFoundException.class, 
            () -> seguimientoService.agendarCitaDeSeguimiento(dto)
        );

        assertEquals("La consulta de origen no existe.", excepcion.getMessage());
        
        // Verificar que el proceso se interrumpió
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCitaDeSeguimiento_EstadoNoEsPendiente_LanzaIllegalStateException() {
        // Arrange
        UUID idConsultaOrigen = UUID.randomUUID();
        AgendarSeguimientoRequestDTO dto = new AgendarSeguimientoRequestDTO();
        dto.setIdConsultaOrigen(idConsultaOrigen);

        ConsultaModel consulta = new ConsultaModel();
        consulta.setEstadoSeguimiento("AGENDADO"); // Ya no está PENDIENTE

        when(consultaRepository.findById(idConsultaOrigen)).thenReturn(Optional.of(consulta));

        // Act & Assert
        IllegalStateException excepcion = assertThrows(
            IllegalStateException.class, 
            () -> seguimientoService.agendarCitaDeSeguimiento(dto)
        );

        assertEquals("Esta consulta ya fue agendada o cancelada previamente.", excepcion.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCitaDeSeguimiento_EstadoAgendadoNoConfigurado_LanzaIllegalStateException() {
        // Arrange
        UUID idConsultaOrigen = UUID.randomUUID();
        AgendarSeguimientoRequestDTO dto = new AgendarSeguimientoRequestDTO();
        dto.setIdConsultaOrigen(idConsultaOrigen);

        ExpedienteModel expediente = new ExpedienteModel();
        expediente.setEstudiante(new EstudiantesModel());
        CitaModel citaOrigen = new CitaModel();
        citaOrigen.setMedico(new MedicoModel());

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsultaOrigen);
        consulta.setEstadoSeguimiento("PENDIENTE");
        consulta.setExpediente(expediente);
        consulta.setCita(citaOrigen);

        when(consultaRepository.findById(idConsultaOrigen)).thenReturn(Optional.of(consulta));
        when(estadoCitasRepository.findByEstadoIgnoreCase("Agendado")).thenReturn(Optional.empty()); // Falla al buscar estado

        // Act & Assert
        IllegalStateException excepcion = assertThrows(
            IllegalStateException.class, 
            () -> seguimientoService.agendarCitaDeSeguimiento(dto)
        );

        assertEquals("Estado 'Agendado' no configurado.", excepcion.getMessage());
        verify(citaRepository, never()).save(any());
    }
}