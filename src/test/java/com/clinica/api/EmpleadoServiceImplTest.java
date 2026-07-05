package com.clinica.api;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloUsuarios.EmpleadoRepository;
import com.clinica.api.Services.ModuloUsuarios.EmpleadoServiceImpl;

@ExtendWith(MockitoExtension.class)
class EmpleadoServiceImplTest {

    @Mock
    private EmpleadoRepository empleadoRepository;

    @InjectMocks
    private EmpleadoServiceImpl empleadoServiceImpl;

    @Test
    void obtenerTodosLosUsuarios_deberiaRetornarListaDeEmpleados() {
        // Arrange
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Carlos");
        persona.setPrimerApellido("Martínez");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setIdempleado(UUID.randomUUID());
        empleado.setPersona(persona);

        when(empleadoRepository.findAll()).thenReturn(List.of(empleado));

        // Act
        List<EmpleadoModel> resultado = empleadoServiceImpl.obtenerTodosLosUsuarios();

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getPersona().getPrimerNombre()).isEqualTo("Carlos");
        verify(empleadoRepository, times(1)).findAll();
    }

    @Test
    void obtenerTodosLosUsuarios_deberiaRetornarListaVaciaSiNoHayEmpleados() {
        when(empleadoRepository.findAll()).thenReturn(List.of());

        List<EmpleadoModel> resultado = empleadoServiceImpl.obtenerTodosLosUsuarios();

        assertThat(resultado).isEmpty();
        verify(empleadoRepository, times(1)).findAll();
    }
}