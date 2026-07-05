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

import com.clinica.api.Models.ModuloExpedientes.CentroModel;
import com.clinica.api.Repository.ModuloExpedientes.CentroRepository;
import com.clinica.api.Services.ModuloExpedientes.CentroServiceImpl;

@ExtendWith(MockitoExtension.class)
class CentroServiceImplTest {

    @Mock
    private CentroRepository centroRepository;

    @InjectMocks
    private CentroServiceImpl centroService;

    @Test
    void obtenerTodosLosCentros_ConDatos_RetornaListaDeCentros() {
        // 1. Arrange
        CentroModel centroCU = new CentroModel();
        centroCU.setIdcentro(UUID.randomUUID());
        centroCU.setNombrecentro("Ciudad Universitaria");

        CentroModel centroVS = new CentroModel();
        centroVS.setIdcentro(UUID.randomUUID());
        centroVS.setNombrecentro("Valle de Sula");

        when(centroRepository.findAll()).thenReturn(Arrays.asList(centroCU, centroVS));

        // 2. Act
        List<CentroModel> resultado = centroService.obtenerTodosLosCentros();

        // 3. Assert
        assertNotNull(resultado, "La lista devuelta no debe ser nula");
        assertEquals(2, resultado.size(), "Deberían retornar exactamente 2 centros universitarios");
        assertEquals("Ciudad Universitaria", resultado.get(0).getNombrecentro());
        assertEquals("Valle de Sula", resultado.get(1).getNombrecentro());
        
        verify(centroRepository, times(1)).findAll();
    }

    @Test
    void obtenerTodosLosCentros_SinDatos_RetornaListaVacia() {
        // 1. Arrange
        when(centroRepository.findAll()).thenReturn(Collections.emptyList());

        // 2. Act
        List<CentroModel> resultado = centroService.obtenerTodosLosCentros();

        // 3. Assert
        assertNotNull(resultado, "Incluso sin registros, la lista no debe ser nula");
        assertTrue(resultado.isEmpty(), "La lista de centros debe estar vacía");
        
        verify(centroRepository, times(1)).findAll();
    }
}
