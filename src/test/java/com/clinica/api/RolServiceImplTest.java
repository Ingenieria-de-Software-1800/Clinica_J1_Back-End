package com.clinica.api;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Repository.ModuloLogin.RolRepository;
import com.clinica.api.Services.ModuloUsuarios.RolServiceImpl;

@ExtendWith(MockitoExtension.class)
class RolServiceImplTest {

    @Mock
    private RolRepository rolRepository;

    @InjectMocks
    private RolServiceImpl rolService;

    @Test
    void obtenerRolesPermitidos_OperadorRecepcionista_FiltraSoloEstudiantes() {
        // Arrange
        RolModel rolEstudiante = new RolModel();
        rolEstudiante.setIdrol(UUID.randomUUID());
        rolEstudiante.setNombrerol("ESTUDIANTES");

        RolModel rolDoctor = new RolModel();
        rolDoctor.setIdrol(UUID.randomUUID());
        rolDoctor.setNombrerol("DOCTORES");

        // Simulamos que la base de datos devuelve varios roles
        when(rolRepository.findAll()).thenReturn(Arrays.asList(rolEstudiante, rolDoctor));

        // Act
        List<RolModel> resultado = rolService.obtenerRolesPermitidos("RECEPCIONISTA");

        // Assert
        assertEquals(1, resultado.size(), "Debería devolver solo un rol");
        assertEquals("ESTUDIANTES", resultado.get(0).getNombrerol(), "El rol permitido debe ser ESTUDIANTES");
        verify(rolRepository, times(1)).findAll();
    }

    @Test
    void obtenerRolesPermitidos_OperadorAdministrador_RetornaTodosLosRoles() {
        // Arrange
        RolModel rolEstudiante = new RolModel();
        rolEstudiante.setNombrerol("ESTUDIANTES");

        RolModel rolDoctor = new RolModel();
        rolDoctor.setNombrerol("DOCTORES");

        when(rolRepository.findAll()).thenReturn(Arrays.asList(rolEstudiante, rolDoctor));

        // Act
        List<RolModel> resultado = rolService.obtenerRolesPermitidos("ADMINISTRADOR");

        // Assert
        assertEquals(2, resultado.size(), "El administrador debería ver todos los roles");
        verify(rolRepository, times(1)).findAll();
    }

    @Test
    void obtenerRolesPermitidos_OperadorDesconocidoOTercero_RetornaListaVacia() {
        // Arrange
        RolModel rolEstudiante = new RolModel();
        rolEstudiante.setNombrerol("ESTUDIANTES");

        when(rolRepository.findAll()).thenReturn(Arrays.asList(rolEstudiante));

        // Act
        List<RolModel> resultado = rolService.obtenerRolesPermitidos("LABORATORIO");

        // Assert
        assertTrue(resultado.isEmpty(), "Un rol sin permisos explícitos debe recibir una lista vacía");
        verify(rolRepository, times(1)).findAll();
    }
}