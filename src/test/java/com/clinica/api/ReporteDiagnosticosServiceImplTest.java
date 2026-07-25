package com.clinica.api;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloReportes.ReporteTopDiagnosticosDTO;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Services.ModuloReportes.ReporteDiagnosticosServiceImpl;
import com.clinica.api.Utils.PdfTopDiagnosticosGenerator;

@ExtendWith(MockitoExtension.class)
class ReporteDiagnosticosServiceImplTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @Mock
    private PdfTopDiagnosticosGenerator pdfGenerator;

    @InjectMocks
    private ReporteDiagnosticosServiceImpl reporteService;

    @Test
    void obtenerTopDiagnosticos_SemestreUno_RetornaDtoCorrecto() {
        // Arrange
        int semestre = 1;
        int anio = 2026;

        // Usamos Arrays.asList para evitar errores de inferencia con Object[]
        List<Object[]> listaSimulada = Arrays.asList(
            new Object[]{"Medicina General", "Faringitis Aguda", 15L},
            new Object[]{"Medicina General", "Migraña", 10L}
        );

        when(consultaRepository.obtenerTopDiagnosticosPorSemestreRaw(
                eq(anio), eq(1), eq(6)))
            .thenReturn(listaSimulada);

        // Act
        ReporteTopDiagnosticosDTO resultado = reporteService.obtenerTopDiagnosticosPorSemestre(semestre, anio);

        // Assert
        assertNotNull(resultado);
        assertEquals(semestre, resultado.getSemestre());
        assertEquals(anio, resultado.getAnio());
        assertEquals(2, resultado.getDiagnosticos().size());
        
        assertEquals("Medicina General", resultado.getDiagnosticos().get(0).getCategoria());
        assertEquals("Faringitis Aguda", resultado.getDiagnosticos().get(0).getDiagnostico());
        assertEquals(15L, resultado.getDiagnosticos().get(0).getFrecuencia());
        
        verify(consultaRepository, times(1)).obtenerTopDiagnosticosPorSemestreRaw(
                eq(anio), eq(1), eq(6));
    }

    @Test
    void obtenerTopDiagnosticos_SemestreDos_CalculaMesesCorrectamente() {
        // Arrange
        int semestre = 2;
        int anio = 2025;

        List<Object[]> listaSimulada = Arrays.<Object[]>asList(
            new Object[]{"Odontología", "Caries", 8L}
        );

        when(consultaRepository.obtenerTopDiagnosticosPorSemestreRaw(
                eq(anio), eq(7), eq(12)))
            .thenReturn(listaSimulada);

        // Act
        ReporteTopDiagnosticosDTO resultado = reporteService.obtenerTopDiagnosticosPorSemestre(semestre, anio);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getDiagnosticos().size());
        assertEquals("Odontología", resultado.getDiagnosticos().get(0).getCategoria());
        
        verify(consultaRepository, times(1)).obtenerTopDiagnosticosPorSemestreRaw(
                eq(anio), eq(7), eq(12));
    }

    @Test
    void obtenerTopDiagnosticos_SemestreInvalido_LanzaExcepcion() {
        // Arrange
        int semestreInvalido = 3;
        int anio = 2026;

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> reporteService.obtenerTopDiagnosticosPorSemestre(semestreInvalido, anio)
        );

        assertEquals("El semestre debe ser 1 o 2.", excepcion.getMessage());
    }

    @Test
    void exportarTopDiagnosticosPdf_DelegaCorrectamenteAlGenerador() {
        // Arrange
        int semestre = 1;
        int anio = 2026;
        byte[] pdfEsperado = new byte[]{1, 2, 3, 4};

        List<Object[]> listaSimulada = Arrays.<Object[]>asList(
            new Object[]{"Psicología", "Ansiedad", 5L}
        );

        when(consultaRepository.obtenerTopDiagnosticosPorSemestreRaw(
                eq(anio), eq(1), eq(6)))
            .thenReturn(listaSimulada);
        
        when(pdfGenerator.generarReportePdf(any(ReporteTopDiagnosticosDTO.class)))
            .thenReturn(pdfEsperado);

        // Act
        byte[] resultadoPdf = reporteService.exportarTopDiagnosticosPdf(semestre, anio);

        // Assert
        assertNotNull(resultadoPdf);
        assertEquals(pdfEsperado, resultadoPdf);
        
        verify(pdfGenerator, times(1)).generarReportePdf(any(ReporteTopDiagnosticosDTO.class));
    }
}