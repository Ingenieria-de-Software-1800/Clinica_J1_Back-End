package com.clinica.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;


import org.junit.jupiter.api.Assertions;
import java.util.Optional;
import java.util.UUID;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.clinica.api.Controller.ModuloExpedientes.EstudianteController;
import com.clinica.api.DTO.ModuloExpedientes.EstudianteAuthDTO;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;



import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class EstudianteControllerTest {

    @Mock
    private EstudianteRepository estudianteRepository;

    @Mock
    private ExpedienteRepository expedienteRepository;

    @InjectMocks
    private EstudianteController estudianteController;
    
    @Test
    void buscarPorCuenta_CuentaValida_RetornaEstudiante(){

        String noCuenta = "202110001234";
        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setNoCuenta(noCuenta);

        when(estudianteRepository.findByNoCuenta(noCuenta)).thenReturn(Optional.of(estudianteMock));

        ResponseEntity<EstudiantesModel> response = estudianteController.buscarPorCuenta(noCuenta);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertNotNull( response.getBody());

        assertEquals(noCuenta, response.getBody().getNoCuenta());


    }

    //2
    @Test
    void buscarPorCuenta_CuentaInexistente_LanzaEntityNotFoundException(){

        String noCuenta = "no-existe";
        when(estudianteRepository.findByNoCuenta(noCuenta)).thenReturn(Optional.empty());

      EntityNotFoundException ex = Assertions.assertThrows(EntityNotFoundException.class, 
        () -> {estudianteController.buscarPorCuenta(noCuenta);});
        assertEquals("No se encontró estudiante con esa cuenta.", ex.getMessage());
    }

    //Test 3 /me
    @Test
    void obtenerMiPerfilEstudiante_ConExpediente_RetornaAmbosIds() {
        // Arrange
        String correo = "miguel.angel@unah.hn";
        UUID idEstudiante = UUID.randomUUID();
        UUID idExpediente = UUID.randomUUID();
 
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Miguel");
        persona.setPrimerApellido("Angel");
 
        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(idEstudiante);
        estudianteMock.setPersona(persona);
        estudianteMock.setNoCuenta("20211000456");
 
        ExpedienteModel expedienteMock = new ExpedienteModel();
        expedienteMock.setIdexpediente(idExpediente);
 
        java.security.Principal principalMock = mock(java.security.Principal.class);
        when(principalMock.getName()).thenReturn(correo);
 
        when(estudianteRepository.findByUsuario_CorreoInstitucional(correo))
                .thenReturn(java.util.Optional.of(estudianteMock));
        when(expedienteRepository.findByEstudiante_Idestudiante(idEstudiante))
                .thenReturn(expedienteMock);
 
        // Act
        ResponseEntity<?> response = estudianteController.obtenerMiPerfilEstudiante(principalMock);
 
        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
 
        EstudianteAuthDTO body = (EstudianteAuthDTO) response.getBody();
        assertEquals(idEstudiante, body.getIdEstudiante());
        assertEquals(idExpediente, body.getIdExpediente());
        assertEquals("Miguel Angel", body.getNombreCompleto());
        assertEquals("20211000456", body.getNoCuenta());
 
        verify(estudianteRepository, times(1)).findByUsuario_CorreoInstitucional(correo);
        verify(expedienteRepository, times(1)).findByEstudiante_Idestudiante(idEstudiante);
    }
 

    // TEST 4: /me — estudiante válido pero SIN expediente creado aún
    // (el caso que antes rompía el agendamiento con el ID equivocado)

    @Test
    void obtenerMiPerfilEstudiante_SinExpediente_RetornaIdExpedienteNull() {
        // Arrange
        String correo = "maria.lopez@unah.hn";
        UUID idEstudiante = UUID.randomUUID();
 
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Maria");
        persona.setPrimerApellido("Lopez");
 
        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(idEstudiante);
        estudianteMock.setPersona(persona);
        estudianteMock.setNoCuenta("20231000789");
 
        java.security.Principal principalMock = mock(java.security.Principal.class);
        when(principalMock.getName()).thenReturn(correo);
 
        when(estudianteRepository.findByUsuario_CorreoInstitucional(correo))
                .thenReturn(java.util.Optional.of(estudianteMock));
        // Aún no tiene expediente creado -> el repositorio devuelve null
        when(expedienteRepository.findByEstudiante_Idestudiante(idEstudiante))
                .thenReturn(null);
 
        // Act
        ResponseEntity<?> response = estudianteController.obtenerMiPerfilEstudiante(principalMock);
 
        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        EstudianteAuthDTO body = (EstudianteAuthDTO) response.getBody();
        assertEquals(idEstudiante, body.getIdEstudiante());
        assertNull(body.getIdExpediente(), "idExpediente debe ser null si aún no existe expediente");
    }
 
   
    // TEST 5: /me —  válido pero no pertenece a un estudiante (404)
    
    @Test
    void obtenerMiPerfilEstudiante_CorreoSinPerfilDeEstudiante_Retorna404() {
        // Arrange: por ejemplo, un recepcionista o médico llamando este endpoint
        String correo = "recepcionista@unah.hn";
 
        java.security.Principal principalMock = mock(java.security.Principal.class);
        when(principalMock.getName()).thenReturn(correo);
 
        when(estudianteRepository.findByUsuario_CorreoInstitucional(correo))
                .thenReturn(java.util.Optional.empty());
 
        // Act
        ResponseEntity<?> response = estudianteController.obtenerMiPerfilEstudiante(principalMock);
 
        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("No se encontró un perfil de estudiante asociado a este usuario.", response.getBody());
 
        verify(expedienteRepository, never()).findByEstudiante_Idestudiante(any());
    }
}
