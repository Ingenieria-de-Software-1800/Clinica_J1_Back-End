package com.clinica.api;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when; // Ajusta este import según el nombre real de tu clase
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ObtenerMedicoDTO;
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.EspecialidadModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Repository.MedicoRepository;
import com.clinica.api.Services.MedicoServiceImpl;

@ExtendWith(MockitoExtension.class)
class MedicoServiceImplTest {

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private MedicoServiceImpl medicoService;

    @Test
    void obtenerTodosLosMedicos_ConDatos_RetornaListaMapeada() {
        // Arrange
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Ana");
        persona.setPrimerApellido("García");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(persona);

        // Si tu modelo se llama EspecialidadModel, ajusta esta línea
        EspecialidadModel especialidad = new EspecialidadModel();
        especialidad.setNombreespecialidad("Psicología");

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());
        medico.setHorainicio(LocalTime.of(8, 0));
        medico.setHorafin(LocalTime.of(16, 0));
        medico.setEmpleado(empleado);
        medico.setEspecialidad(especialidad);

        when(medicoRepository.findAll()).thenReturn(Arrays.asList(medico));

        // Act
        List<ObtenerMedicoDTO> resultado = medicoService.obtenerTodosLosMedicos();

        // Assert
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals("Ana García", resultado.get(0).getNombreCompleto());
        assertEquals("Psicología", resultado.get(0).getEspecialidad());
        assertEquals("08:00 - 16:00", resultado.get(0).getHorarioAtencion());

        verify(medicoRepository, times(1)).findAll();
    }

    @Test
    void obtenerTodosLosMedicos_SinDatos_RetornaListaVacia() {
        // Arrange
        when(medicoRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<ObtenerMedicoDTO> resultado = medicoService.obtenerTodosLosMedicos();

        // Assert
        assertTrue(resultado.isEmpty(), "Si no hay médicos, debe retornar una lista vacía");
        verify(medicoRepository, times(1)).findAll();
    }

    // ==========================================
    // PRUEBAS DEL PERFIL AUTENTICADO (/me)
    // ==========================================

    @Test
    void obtenerPerfilMedicoAutenticado_UsuarioEsMedico_RetornaDTO() {
        // Arrange
        String correoMock = "doctor@unah.hn";
        
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Roberto");
        persona.setPrimerApellido("Gomez");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(persona);

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());
        medico.setEmpleado(empleado);

        when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correoMock))
            .thenReturn(java.util.Optional.of(medico));

        // Act
        com.clinica.api.DTO.MedicoAuthDTO resultado = medicoService.obtenerPerfilMedicoAutenticado(correoMock);

        // Assert
        assertNotNull(resultado);
        assertEquals(medico.getIdmedico(), resultado.getIdMedico());
        assertEquals("Roberto Gomez", resultado.getNombreCompleto());
        verify(medicoRepository, times(1)).findByEmpleado_Usuario_CorreoInstitucional(correoMock);
    }

    @Test
    void obtenerPerfilMedicoAutenticado_UsuarioNoEsMedico_LanzaException() {
        // Arrange
        String correoMock = "recepcion@unah.hn";
        
        when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correoMock))
            .thenReturn(java.util.Optional.empty());

        // Act & Assert
        jakarta.persistence.EntityNotFoundException excepcion = assertThrows(
            jakarta.persistence.EntityNotFoundException.class, 
            () -> medicoService.obtenerPerfilMedicoAutenticado(correoMock)
        );

        assertEquals("No se encontró un perfil de médico asociado a este usuario.", excepcion.getMessage());
        verify(medicoRepository, times(1)).findByEmpleado_Usuario_CorreoInstitucional(correoMock);
    }
}