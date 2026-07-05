package com.clinica.api;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.clinica.api.DTO.ModuloExpedientes.ConstanciaIncapacidadDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Services.ModuloExpedientes.DocumentoServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class DocumentoMedicoServiceImplTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @InjectMocks
    private DocumentoServiceImpl documentoService;

    @Test
    void generarConstancia_ConDiasDeReposo_RetornaDtoCompleto() {
        // --- 1. ARRANGE (Preparar el grafo de objetos) ---
        UUID idConsulta = UUID.randomUUID();
        
        // Persona y Estudiante (Sin tabla carreras)
        PersonaModel personaEst = new PersonaModel();
        personaEst.setPrimerNombre("David");
        personaEst.setPrimerApellido("Sanchez");
        
        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setNoCuenta("20191000000");
        estudiante.setPersona(personaEst);
        estudiante.setCarrera("Ingeniería en Sistemas"); // ✅ CORREGIDO: Se asigna directo como String
        
        ExpedienteModel expediente = new ExpedienteModel();
        expediente.setEstudiante(estudiante);

        // Persona, Empleado, Medico
        PersonaModel personaMed = new PersonaModel();
        personaMed.setPrimerNombre("Gregory");
        personaMed.setPrimerApellido("House");
        
        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(personaMed);
        
        EspecialidadModel especialidad = new EspecialidadModel();
        especialidad.setNombreespecialidad("Medicina Interna");
        
        MedicoModel medico = new MedicoModel();
        medico.setEmpleado(empleado);
        medico.setEspecialidad(especialidad);
        
        CitaModel cita = new CitaModel();
        cita.setMedico(medico);

        // La Consulta (Con 3 días de reposo)
        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);
        consulta.setFecha(LocalDate.of(2026, 6, 27));
        consulta.setDiagnostico("Gripe severa");
        consulta.setDiasReposo(3);
        consulta.setExpediente(expediente);
        consulta.setCita(cita);

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));

        // --- 2. ACT ---
        ConstanciaIncapacidadDTO resultado = documentoService.generarConstanciaIncapacidadDTO(idConsulta);

        // --- 3. ASSERT ---
        assertNotNull(resultado);
        assertEquals("David Sanchez", resultado.getPacienteNombreCompleto());
        assertEquals("20191000000", resultado.getNumeroCuenta());
        assertEquals("Ingeniería en Sistemas", resultado.getCarrera()); 
        assertEquals("Dr/Dra. Gregory House", resultado.getMedicoNombreCompleto());
        assertEquals("Medicina Interna", resultado.getEspecialidadMedico());
        assertEquals(3, resultado.getDiasReposo());
        
        // Verifica que calculó la reincorporación correctamente (27 + 3 = 30)
        assertEquals(LocalDate.of(2026, 6, 30), resultado.getFechaReincorporacion()); 
    }

    @Test
    void generarConstancia_SinDiasDeReposo_LanzaExcepcion() {
        // --- 1. ARRANGE ---
        UUID idConsulta = UUID.randomUUID();
        ConsultaModel consulta = new ConsultaModel();
        consulta.setDiasReposo(0); // Cero días de incapacidad

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));

        // --- 2 & 3. ACT & ASSERT ---
        IllegalStateException excepcion = assertThrows(
            IllegalStateException.class, 
            () -> documentoService.generarConstanciaIncapacidadDTO(idConsulta)
        );

        assertEquals("No se puede emitir constancia: La consulta no tiene días de incapacidad asignados.", excepcion.getMessage());
    }
}