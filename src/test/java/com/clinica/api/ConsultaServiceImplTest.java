package com.clinica.api;

import java.time.LocalDate;
import java.util.Collections;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.HistorialDTO;
import com.clinica.api.DTO.RegistroConsultaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Services.ConsultaServiceImpl;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceImplTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @Mock
    private ExpedienteRepository expedienteRepository;

    @Mock
    private CitaRepository citaRepository;

    @InjectMocks
    private ConsultaServiceImpl consultaService;

    // ==========================================
    // PRUEBAS DE HISTORIAL CLÍNICO (HU-03)
    // ==========================================

    @Test
    void obtenerHistorial_ConConsultas_RetornaListaMapeada() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Juan");
        persona.setPrimerApellido("Perez");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(persona);

        MedicoModel medico = new MedicoModel();
        medico.setEmpleado(empleado);

        CitaModel cita = new CitaModel();
        cita.setMedico(medico);

        ConsultaModel consulta = new ConsultaModel();
        consulta.setFecha(LocalDate.of(2025, 10, 15));
        consulta.setCampo("Medicina General");
        consulta.setDiagnostico("Gripe");
        consulta.setCita(cita);

        when(consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente))
            .thenReturn(List.of(consulta));

        // Act
        List<HistorialDTO> resultado = consultaService.obtenerHistorialPorExpediente(idExpediente);

        // Assert
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals("Juan Perez", resultado.get(0).getNombreMedico());
        assertEquals("Medicina General", resultado.get(0).getAreaAtencion());
        verify(consultaRepository, times(1)).findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);
    }

    @Test
    void obtenerHistorial_SinConsultas_RetornaListaVacia() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        when(consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente))
            .thenReturn(Collections.emptyList());

        // Act
        List<HistorialDTO> resultado = consultaService.obtenerHistorialPorExpediente(idExpediente);

        // Assert
        assertTrue(resultado.isEmpty());
        verify(consultaRepository, times(1)).findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);
    }

    // ==========================================
    // PRUEBAS DE REGISTRO DE CONSULTAS
    // ==========================================

    @Test
    void registrarConsulta_DatosValidos_GuardaExitosamente() {
        // Arrange
        RegistroConsultaDTO dto = new RegistroConsultaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());
        dto.setCampo("Odontología");
        dto.setDiagnostico("Caries leve, se recomienda limpieza");

        ExpedienteModel expedienteMock = new ExpedienteModel();
        CitaModel citaMock = new CitaModel();

        when(expedienteRepository.findById(dto.getIdExpediente())).thenReturn(Optional.of(expedienteMock));
        when(citaRepository.findById(dto.getIdCita())).thenReturn(Optional.of(citaMock));
        
        // Simulamos el comportamiento del .save() retornando el mismo objeto inyectado
        when(consultaRepository.save(any(ConsultaModel.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ConsultaModel resultado = consultaService.registrarConsulta(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Odontología", resultado.getCampo());
        assertEquals(LocalDate.now(), resultado.getFecha());
        assertEquals("Caries leve, se recomienda limpieza", resultado.getDiagnostico());
        verify(consultaRepository, times(1)).save(any(ConsultaModel.class));
    }

    @Test
    void registrarConsulta_ExpedienteNoExiste_LanzaExcepcion() {
        // Arrange
        RegistroConsultaDTO dto = new RegistroConsultaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());
        
        when(expedienteRepository.findById(dto.getIdExpediente())).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> consultaService.registrarConsulta(dto)
        );

        assertEquals("Error: El expediente indicado no existe.", excepcion.getMessage());
        // Verificamos de forma estricta que jamás intentó guardar nada en la base de datos
        verify(consultaRepository, never()).save(any());
    }
}