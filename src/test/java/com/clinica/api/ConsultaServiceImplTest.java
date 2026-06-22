package com.clinica.api;


import java.math.BigDecimal;
import java.time.LocalDate;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.EstudianteInformacionModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;
import com.clinica.api.Repository.EstudianteInformacionRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Services.ConsultaServiceImpl;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceImplTest {

    @Mock private ConsultaRepository consultaRepository;
    @Mock private ExpedienteRepository expedienteRepository;
    @Mock private CitaRepository citaRepository;
    @Mock private EstudianteInformacionRepository informacionRepository;

    @InjectMocks 
    private ConsultaServiceImpl consultaService;

@Test
    void registrarAtencionMedica_DatosCorrectos_GuardaConsultaYActualizaInformacion() {
        // Arrange
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());
        dto.setCampo("Medicina General");
        dto.setSintomas("Dolor de cabeza");
        dto.setDiagnostico("Migraña");
        dto.setTratamiento("Paracetamol");
        // Nuevos datos vitales
        dto.setEstatura(new BigDecimal("1.75"));
        dto.setPeso(new BigDecimal("70.5"));
        dto.setDiabetes(false);

        // Simulamos el estudiante y expediente
        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(UUID.randomUUID());

        ExpedienteModel expedienteMock = new ExpedienteModel();
        expedienteMock.setEstudiante(estudianteMock);

        lenient().when(expedienteRepository.findById(dto.getIdExpediente())).thenReturn(Optional.of(expedienteMock));
        lenient().when(citaRepository.findById(dto.getIdCita())).thenReturn(Optional.of(new CitaModel()));
        
        // Simulamos que es su primera vez (no tiene registro de información previo)
        lenient().when(informacionRepository.findByEstudiante_Idestudiante(estudianteMock.getIdestudiante()))
                 .thenReturn(Optional.empty());

        when(informacionRepository.save(any(EstudianteInformacionModel.class))).thenAnswer(i -> i.getArguments()[0]);
        when(consultaRepository.save(any(ConsultaModel.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ConsultaModel resultado = consultaService.registrarAtencionMedica(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals(LocalDate.now(), resultado.getFecha());
        
        // Validamos que se guardó la información física en la base de datos
        verify(informacionRepository, times(1)).save(any(EstudianteInformacionModel.class));
        verify(consultaRepository, times(1)).save(any(ConsultaModel.class));
    }

    @Test
    void registrarAtencionMedica_ExpedienteNoExiste_LanzaExcepcionYNoGuardaNada() {
        // Arrange
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());

        when(expedienteRepository.findById(dto.getIdExpediente())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> consultaService.registrarAtencionMedica(dto)
        );

        assertEquals("El expediente indicado no existe en el sistema.", excepcion.getMessage());
        
        // Validar que si falla temprano (Fail-Fast), JAMÁS intente guardar info ni consultas
        verify(informacionRepository, never()).save(any());
        verify(consultaRepository, never()).save(any());
    }

    // ==========================================
    // PRUEBAS DE HISTORIAL CLÍNICO (HU-03)
    // ==========================================

    @Test
    void obtenerHistorialClinico_ConConsultas_RetornaListaTransformada() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        
        // Armando el "Mock" del Médico (Navegación de relaciones)
        com.clinica.api.Models.PersonaModel persona = new com.clinica.api.Models.PersonaModel();
        persona.setPrimerNombre("Roberto");
        persona.setPrimerApellido("Gomez");

        com.clinica.api.Models.EmpleadoModel empleado = new com.clinica.api.Models.EmpleadoModel();
        empleado.setPersona(persona);

        com.clinica.api.Models.MedicoModel medico = new com.clinica.api.Models.MedicoModel();
        medico.setEmpleado(empleado);

        com.clinica.api.Models.CitaModel cita = new com.clinica.api.Models.CitaModel();
        cita.setMedico(medico);

        // Armando el "Mock" de la Consulta
        ConsultaModel consulta = new ConsultaModel();
        consulta.setFecha(LocalDate.of(2026, 5, 20));
        consulta.setCampo("Psicología");
        consulta.setDiagnostico("Estrés académico");
        consulta.setCita(cita);

        when(expedienteRepository.existsById(idExpediente)).thenReturn(true);
        when(consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente))
            .thenReturn(java.util.List.of(consulta));

        // Act
        java.util.List<com.clinica.api.DTO.HistorialConsultaDTO> resultado = consultaService.obtenerHistorialClinico(idExpediente);

        // Assert
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals(LocalDate.of(2026, 5, 20), resultado.get(0).getFecha());
        assertEquals("Psicología", resultado.get(0).getAreaAtencion());
        assertEquals("Estrés académico", resultado.get(0).getDiagnostico());
        assertEquals("Roberto Gomez", resultado.get(0).getNombreMedico());
        
        verify(consultaRepository, times(1)).findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);
    }

    @Test
    void obtenerHistorialClinico_SinConsultas_RetornaListaVacia() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        
        when(expedienteRepository.existsById(idExpediente)).thenReturn(true);
        when(consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente))
            .thenReturn(java.util.Collections.emptyList());

        // Act
        java.util.List<com.clinica.api.DTO.HistorialConsultaDTO> resultado = consultaService.obtenerHistorialClinico(idExpediente);

        // Assert
        assertTrue(resultado.isEmpty(), "Un paciente nuevo debe retornar una lista vacía");
        verify(consultaRepository, times(1)).findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);
    }

    @Test
    void obtenerHistorialClinico_ExpedienteNoExiste_LanzaException() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        
        when(expedienteRepository.existsById(idExpediente)).thenReturn(false);

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> consultaService.obtenerHistorialClinico(idExpediente)
        );

        assertEquals("El expediente indicado no existe en el sistema.", excepcion.getMessage());
        // Verificamos que jamás fue a la base de datos a buscar consultas si el expediente no existe
        verify(consultaRepository, never()).findByExpediente_IdexpedienteOrderByFechaDesc(any());
    }
}