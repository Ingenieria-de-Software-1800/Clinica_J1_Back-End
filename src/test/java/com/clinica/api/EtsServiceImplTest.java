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

import com.clinica.api.Models.ModuloExpedientes.EtsModel;
import com.clinica.api.Repository.ModuloExpedientes.EtsRepository;
import com.clinica.api.Services.ModuloExpedientes.EtsServiceImpl;

@ExtendWith(MockitoExtension.class)
class EtsServiceImplTest {

    @Mock
    private EtsRepository etsRepository;

    @InjectMocks
    private EtsServiceImpl etsService;

    @Test
    void obtenerTodasLasEts_ConDatos_RetornaListaDeEts() {
        // 1. Arrange (Preparación de los datos de la imagen)
        EtsModel etsVih = new EtsModel();
        etsVih.setIdEts(UUID.randomUUID());
        etsVih.setNombre("VIH/SIDA");

        EtsModel etsSifilis = new EtsModel();
        etsSifilis.setIdEts(UUID.randomUUID());
        etsSifilis.setNombre("Sifilis");

        EtsModel etsGonorrea = new EtsModel();
        etsGonorrea.setIdEts(UUID.randomUUID());
        etsGonorrea.setNombre("Gonorrea");

        EtsModel etsClamidia = new EtsModel();
        etsClamidia.setIdEts(UUID.randomUUID());
        etsClamidia.setNombre("Clamidia");

        EtsModel etsHerpes = new EtsModel();
        etsHerpes.setIdEts(UUID.randomUUID());
        etsHerpes.setNombre("Herpes Genital");

        EtsModel etsVph = new EtsModel();
        etsVph.setIdEts(UUID.randomUUID());
        etsVph.setNombre("VPH");

        EtsModel etsNinguna = new EtsModel();
        etsNinguna.setIdEts(UUID.randomUUID());
        etsNinguna.setNombre("Ninguna");

        // Simulamos que el repositorio devuelve exactamente esta lista
        when(etsRepository.findAll()).thenReturn(Arrays.asList(
            etsVih, etsSifilis, etsGonorrea, etsClamidia, etsHerpes, etsVph, etsNinguna
        ));

        // 2. Act (Ejecución del servicio)
        List<EtsModel> resultado = etsService.obtenerTodasLasEts();

        // 3. Assert (Verificaciones idénticas a tu ejemplo)
        assertNotNull(resultado, "La lista devuelta no debe ser nula");
        assertEquals(7, resultado.size(), "Deberían retornar exactamente 7 ETS según la imagen");
        
        // Validamos que los primeros nombres coincidan
        assertEquals("VIH/SIDA", resultado.get(0).getNombre());
        assertEquals("Sifilis", resultado.get(1).getNombre());
        assertEquals("Gonorrea", resultado.get(2).getNombre());
        assertEquals("Clamidia", resultado.get(3).getNombre());
        assertEquals("Herpes Genital", resultado.get(4).getNombre());
        assertEquals("VPH", resultado.get(5).getNombre());
        assertEquals("Ninguna", resultado.get(6).getNombre());
        
        // Verificamos que el repositorio haya sido llamado una sola vez
        verify(etsRepository, times(1)).findAll();
    }

    @Test
    void obtenerTodasLasEts_SinDatos_RetornaListaVacia() {
        // 1. Arrange (Simulamos que el repositorio no encuentra nada)
        when(etsRepository.findAll()).thenReturn(Collections.emptyList());

        // 2. Act
        List<EtsModel> resultado = etsService.obtenerTodasLasEts();

        // 3. Assert
        assertNotNull(resultado, "Incluso sin registros, la lista no debe ser nula");
        assertTrue(resultado.isEmpty(), "La lista de ETS debe estar vacía");
        
        verify(etsRepository, times(1)).findAll();
    }
}