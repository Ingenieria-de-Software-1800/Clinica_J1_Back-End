package com.clinica.api;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.Models.ModuloUsuarios.CargoModel;
import com.clinica.api.Repository.ModuloUsuarios.CargoRepository;
import com.clinica.api.Services.ModuloUsuarios.CargoServiceImpl;

@ExtendWith(MockitoExtension.class)
class CargoServiceImplTest {

    @Mock
    private CargoRepository cargoRepository;

    @InjectMocks
    private CargoServiceImpl cargoService;

    @Test
    void obtenerTodosLosCargos_ConDatos_RetornaListaDeCargos() {
        // 1. Arrange
        CargoModel cargoAdmin = new CargoModel();
        cargoAdmin.setIdcargo(UUID.randomUUID());
        cargoAdmin.setNombreCargo("ADMINISTRADOR");

        CargoModel cargoDoctor = new CargoModel();
        cargoDoctor.setIdcargo(UUID.randomUUID());
        cargoDoctor.setNombreCargo("DOCTORES");

        // Simulamos que el repositorio encuentra estos dos cargos
        when(cargoRepository.findAll()).thenReturn(Arrays.asList(cargoAdmin, cargoDoctor));

        // 2. Act
        List<CargoModel> resultado = cargoService.obtenerTodosLosCargos();

        // 3. Assert
        assertNotNull(resultado, "La lista no debería ser nula");
        assertEquals(2, resultado.size(), "Debería retornar exactamente 2 cargos");
        assertEquals("ADMINISTRADOR", resultado.get(0).getNombreCargo());
        assertEquals("DOCTORES", resultado.get(1).getNombreCargo());
        
        // Verificamos que el repositorio fue consultado exactamente una vez
        verify(cargoRepository, times(1)).findAll();
    }

    @Test
    void obtenerTodosLosCargos_SinDatos_RetornaListaVacia() {
        // 1. Arrange
        // Simulamos una base de datos vacía
        when(cargoRepository.findAll()).thenReturn(Collections.emptyList());

        // 2. Act
        List<CargoModel> resultado = cargoService.obtenerTodosLosCargos();

        // 3. Assert
        assertNotNull(resultado, "La lista no debe ser nula, incluso si no hay datos");
        assertTrue(resultado.isEmpty(), "La lista debería estar vacía");
        
        verify(cargoRepository, times(1)).findAll();
    }
}
