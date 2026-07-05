package com.clinica.api;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

import com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloExpedientes.TiposDeSangreModel;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloExpedientes.TiposDeSangreRepository;
import com.clinica.api.Services.ModuloExpedientes.ExpedienteServiceImpl;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class ExpedienteServiceImplTest {

    @Mock private ExpedienteRepository expedienteRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private TiposDeSangreRepository tipoSangreRepository;

    @InjectMocks 
    private ExpedienteServiceImpl expedienteService;

    // ==========================================
    // PRUEBAS DE REGISTRO DE EXPEDIENTE
    // ==========================================

    @Test
    void registrarExpediente_DatosValidos_GuardaExitosamente() {
        // Arrange
        ExpedienteDTO dto = new ExpedienteDTO();
        dto.setIdEstudiante(UUID.randomUUID());
        dto.setIdTipoSangre(UUID.randomUUID());
        dto.setAlergias("Polvo y penicilina");

        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(dto.getIdEstudiante());

        TiposDeSangreModel tipoSangreMock = new TiposDeSangreModel();

        when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.of(estudianteMock));
        when(expedienteRepository.existsByEstudianteIdestudiante(estudianteMock.getIdestudiante())).thenReturn(false);
        when(tipoSangreRepository.findById(dto.getIdTipoSangre())).thenReturn(Optional.of(tipoSangreMock));
        
        when(expedienteRepository.save(any(ExpedienteModel.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ExpedienteModel resultado = expedienteService.registrarExpediente(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Polvo y penicilina", resultado.getAlergias());
        verify(expedienteRepository, times(1)).save(any(ExpedienteModel.class));
    }

    @Test
    void registrarExpediente_EstudianteNoExiste_LanzaException() {
        // Arrange
        ExpedienteDTO dto = new ExpedienteDTO();
        dto.setIdEstudiante(UUID.randomUUID());

        when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
            EntityNotFoundException.class, 
            () -> expedienteService.registrarExpediente(dto)
        );

        assertEquals("No se encontró ningún estudiante con el ID proporcionado.", exception.getMessage());
        verify(expedienteRepository, never()).save(any());
    }

    @Test
    void registrarExpediente_ExpedienteDuplicado_LanzaException() {
        // Arrange
        ExpedienteDTO dto = new ExpedienteDTO();
        dto.setIdEstudiante(UUID.randomUUID());

        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(dto.getIdEstudiante());

        when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.of(estudianteMock));
        // Simulamos que la base de datos dice: "Sí, ya existe un expediente"
        when(expedienteRepository.existsByEstudianteIdestudiante(estudianteMock.getIdestudiante())).thenReturn(true);

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class, 
            () -> expedienteService.registrarExpediente(dto)
        );

        assertEquals("Operación rechazada: El estudiante ya posee un expediente médico activo.", exception.getMessage());
        verify(expedienteRepository, never()).save(any());
    }

    @Test
    void registrarExpediente_TipoSangreInvalido_LanzaException() {
        // Arrange
        ExpedienteDTO dto = new ExpedienteDTO();
        dto.setIdEstudiante(UUID.randomUUID());
        dto.setIdTipoSangre(UUID.randomUUID());

        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(dto.getIdEstudiante());

        when(estudianteRepository.findById(dto.getIdEstudiante())).thenReturn(Optional.of(estudianteMock));
        when(expedienteRepository.existsByEstudianteIdestudiante(estudianteMock.getIdestudiante())).thenReturn(false);
        // Simulamos que el ID de la sangre no existe en el catálogo
        when(tipoSangreRepository.findById(dto.getIdTipoSangre())).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
            EntityNotFoundException.class, 
            () -> expedienteService.registrarExpediente(dto)
        );

        assertEquals("El tipo de sangre seleccionado no es válido.", exception.getMessage());
        verify(expedienteRepository, never()).save(any());
    }

    // ==========================================
    // PRUEBAS DE BÚSQUEDA
    // ==========================================

    @Test
    void buscarPorCuenta_Existe_RetornaExpediente() {
        // Arrange
        String numeroCuenta = "20231001234";
        ExpedienteModel expedienteMock = new ExpedienteModel();
        expedienteMock.setAlergias("Ninguna");

        when(expedienteRepository.findByEstudianteNoCuenta(numeroCuenta)).thenReturn(Optional.of(expedienteMock));

        // Act
        ExpedienteModel resultado = expedienteService.buscarPorCuenta(numeroCuenta);

        // Assert
        assertNotNull(resultado);
        assertEquals("Ninguna", resultado.getAlergias());
    }

    @Test
    void buscarPorCuenta_NoExiste_LanzaException() {
        // Arrange
        String numeroCuenta = "00000000000";
        when(expedienteRepository.findByEstudianteNoCuenta(numeroCuenta)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
            EntityNotFoundException.class, 
            () -> expedienteService.buscarPorCuenta(numeroCuenta)
        );
    }

    @Test
    void buscarPorNombre_ExistenResultados_RetornaLista() {
        // Arrange
        String termino = "Carlos";
        ExpedienteModel expedienteMock = new ExpedienteModel();
        
        when(expedienteRepository.findByEstudiante_Persona_PrimerNombreContainingIgnoreCaseOrEstudiante_Persona_PrimerApellidoContainingIgnoreCase(termino, termino))
            .thenReturn(Arrays.asList(expedienteMock));

        // Act
        List<ExpedienteModel> resultados = expedienteService.buscarPorNombre(termino);

        // Assert
        assertFalse(resultados.isEmpty());
        assertEquals(1, resultados.size());
    }

    @Test
    void buscarPorNombre_SinResultados_LanzaException() {
        // Arrange
        String termino = "Nadie";
        
        when(expedienteRepository.findByEstudiante_Persona_PrimerNombreContainingIgnoreCaseOrEstudiante_Persona_PrimerApellidoContainingIgnoreCase(termino, termino))
            .thenReturn(Collections.emptyList());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
            EntityNotFoundException.class, 
            () -> expedienteService.buscarPorNombre(termino)
        );

        assertEquals("No se encontraron expedientes que coincidan con la búsqueda.", exception.getMessage());
    }


    // ==========================================
    // PRUEBAS DE ACTUALIZAR TIPO DE SANGRE
    // ==========================================

    @Test
    void actualizarTipoSangre_DatosValidos_ActualizaYGuardaExitosamente() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO dto = new com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO();
        dto.setIdTipoSangre(UUID.randomUUID());

        ExpedienteModel expedienteMock = new ExpedienteModel();
        com.clinica.api.Models.ModuloExpedientes.TiposDeSangreModel nuevaSangreMock = new com.clinica.api.Models.ModuloExpedientes.TiposDeSangreModel();
        nuevaSangreMock.setTipoSangre("O+"); // Ajusta al nombre real de tu campo si es distinto

        when(expedienteRepository.findById(idExpediente)).thenReturn(Optional.of(expedienteMock));
        when(tipoSangreRepository.findById(dto.getIdTipoSangre())).thenReturn(Optional.of(nuevaSangreMock));
        
        when(expedienteRepository.save(any(ExpedienteModel.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ExpedienteModel resultado = expedienteService.actualizarTipoSangre(idExpediente, dto);

        // Assert
        assertNotNull(resultado);
        assertEquals("O+", resultado.getTipoSangre().getTipoSangre());
        verify(expedienteRepository, times(1)).save(any(ExpedienteModel.class));
    }

    @Test
    void actualizarTipoSangre_ExpedienteNoExiste_LanzaException() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO dto = new com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO();
        
        when(expedienteRepository.findById(idExpediente)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
            EntityNotFoundException.class, 
            () -> expedienteService.actualizarTipoSangre(idExpediente, dto)
        );

        assertEquals("No se encontró el expediente médico indicado.", exception.getMessage());
        verify(tipoSangreRepository, never()).findById(any());
        verify(expedienteRepository, never()).save(any());
    }

    @Test
    void actualizarTipoSangre_TipoSangreNoExiste_LanzaException() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO dto = new com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO();
        dto.setIdTipoSangre(UUID.randomUUID());

        when(expedienteRepository.findById(idExpediente)).thenReturn(Optional.of(new ExpedienteModel()));
        when(tipoSangreRepository.findById(dto.getIdTipoSangre())).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
            EntityNotFoundException.class, 
            () -> expedienteService.actualizarTipoSangre(idExpediente, dto)
        );

        assertEquals("El tipo de sangre seleccionado no existe en el catálogo.", exception.getMessage());
        verify(expedienteRepository, never()).save(any());
    }
}