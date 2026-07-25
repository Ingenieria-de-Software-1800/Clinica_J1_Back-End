package com.clinica.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.clinica.api.Controller.ModuloMedicos.ImprimirRecetaController;
import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO.ImprimirMedicamentosDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Services.ModuloMedicos.RecetaService;

@ExtendWith(MockitoExtension.class)
class ImprimirRecetaControllerTest {

    @Mock
    private RecetaService recetaService;

    @InjectMocks
    private ImprimirRecetaController imprimirRecetaController;

    @Test
    void obtenerDocumentoImpresion_ConRecetaExistente_RetornaStatus200YDocumentoCompleto() {

        UUID idConsulta = UUID.randomUUID();

        ImprimirMedicamentosDTO medicamento = new ImprimirMedicamentosDTO(
                "Paracetamol",
                BigDecimal.valueOf(10),
                "Tabletas",
                "500mg cada 8 horas");

        ImprimirRecetaDTO documentoEsperado = new ImprimirRecetaDTO(
                "Área de Salud UNAH",
                "Universidad Nacional AUTONOMA DE HONDURAS, CU, Tegucigalpa",
                "+504 2799-0000",
                "Juan Pérez",
                "20211000001",
                "Dra. María López",
                "Medicina General",
                idConsulta,
                LocalDate.now(),
                true,
                "Paciente con fiebre y tos. Diagnóstico: gripe común. Tratamiento indicado.",
                List.of(medicamento));

        when(recetaService.imprimirRecetaPorConsulta(idConsulta)).thenReturn(documentoEsperado);

        ResponseEntity<ImprimirRecetaDTO> response =
                imprimirRecetaController.obtenerDocumentoImpresion(idConsulta);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Juan Pérez", response.getBody().getNombrePaciente());
        assertEquals("Dra. María López", response.getBody().getNombreMedico());
        assertTrue(response.getBody().isTieneReceta());
        assertEquals(
                "Paciente con fiebre y tos. Diagnóstico: gripe común. Tratamiento indicado.",
                response.getBody().getNotaClinica());
        assertEquals(1, response.getBody().getMedicamentos().size());
        assertEquals("500mg cada 8 horas", response.getBody().getMedicamentos().get(0).getDosis());

        verify(recetaService).imprimirRecetaPorConsulta(eq(idConsulta));
    }

    @Test
    void obtenerDocumentoImpresion_ConRecetaSinMedicamentos_TieneRecetaEsFalse() {

        UUID idConsulta = UUID.randomUUID();

        ImprimirRecetaDTO documentoSinMedicamentos = new ImprimirRecetaDTO(
                "Área de Salud UNAH",
                "Universidad Nacional AUTONOMA DE HONDURAS, CU, Tegucigalpa",
                "+504 2799-0000",
                "Juan Pérez",
                "20211000001",
                "Dra. María López",
                "Medicina General",
                UUID.randomUUID(),
                LocalDate.now(),
                false,
                null,
                List.of());

        when(recetaService.imprimirRecetaPorConsulta(idConsulta)).thenReturn(documentoSinMedicamentos);

        ResponseEntity<ImprimirRecetaDTO> response =
                imprimirRecetaController.obtenerDocumentoImpresion(idConsulta);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMedicamentos().isEmpty());
        assertEquals(false, response.getBody().isTieneReceta());
    }

    @Test
    void obtenerDocumentoImpresion_ConRecetaInexistente_PropagaResourceNotFoundException() {

        UUID idConsulta = UUID.randomUUID();

        when(recetaService.imprimirRecetaPorConsulta(idConsulta))
                .thenThrow(new ResourceNotFoundException("No se encontró una receta para esta consulta."));

        ResourceNotFoundException excepcion = assertThrows(
                ResourceNotFoundException.class,
                () -> imprimirRecetaController.obtenerDocumentoImpresion(idConsulta));

        assertEquals("No se encontró una receta para esta consulta.", excepcion.getMessage());
        verify(recetaService).imprimirRecetaPorConsulta(eq(idConsulta));
    }
}