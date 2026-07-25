package com.clinica.api;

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
import org.springframework.data.domain.PageRequest;

import com.clinica.api.DTO.ModuloReportes.DiagnosticoFrecuenteDTO;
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

        // ¡CORRECCIÓN! Se agrega la "categoría" como primer parámetro para cumplir con el @AllArgsConstructor
        List<DiagnosticoFrecuenteDTO> listaSimulada = List.of(
            new DiagnosticoFrecuenteDTO("Médica", "Faringitis Aguda", 15L),
            new DiagnosticoFrecuenteDTO("Médica", "Migraña", 10L)
        );

        // Semestre 1 = Meses 1 a 6. El límite está hardcodeado a 10 en el servicio.
        when(consultaRepository.obtenerTopDiagnosticosPorSemestre(
                eq(anio), eq(1), eq(6), any(PageRequest.class)))
            .thenReturn(listaSimulada);

        // Act
        ReporteTopDiagnosticosDTO resultado = reporteService.obtenerTopDiagnosticosPorSemestre(semestre, anio);

        // Assert
        assertNotNull(resultado);
        assertEquals(semestre, resultado.getSemestre());
        assertEquals(anio, resultado.getAnio());
        assertEquals(2, resultado.getDiagnosticos().size());
        
        // Verificamos que los datos se mapean bien
        assertEquals("Médica", resultado.getDiagnosticos().get(0).getCategoria());
        assertEquals("Faringitis Aguda", resultado.getDiagnosticos().get(0).getDiagnostico());
        
        // Verificamos que se llamó al repositorio con PageRequest.of(0, 10)
        verify(consultaRepository, times(1)).obtenerTopDiagnosticosPorSemestre(
                eq(anio), eq(1), eq(6), eq(PageRequest.of(0, 10)));
    }

    @Test
    void obtenerTopDiagnosticos_SemestreDos_CalculaMesesCorrectamente() {
        // Arrange
        int semestre = 2;
        int anio = 2025;

        // Semestre 2 = Meses 7 a 12
        when(consultaRepository.obtenerTopDiagnosticosPorSemestre(
                eq(anio), eq(7), eq(12), any(PageRequest.class)))
            .thenReturn(List.of(new DiagnosticoFrecuenteDTO("Odontología", "Caries", 8L)));

        // Act
        ReporteTopDiagnosticosDTO resultado = reporteService.obtenerTopDiagnosticosPorSemestre(semestre, anio);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getDiagnosticos().size());
        
        verify(consultaRepository, times(1)).obtenerTopDiagnosticosPorSemestre(
                eq(anio), eq(7), eq(12), eq(PageRequest.of(0, 10)));
    }

    @Test
    void obtenerTopDiagnosticos_SemestreInvalido_LanzaExcepcion() {
        // Arrange
        int semestreInvalido = 3; // No existe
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
        byte[] pdfEsperado = new byte[]{1, 2, 3, 4}; // PDF simulado

        // Simulamos que el repositorio responde para no romper el flujo
        when(consultaRepository.obtenerTopDiagnosticosPorSemestre(
                eq(anio), eq(1), eq(6), any(PageRequest.class)))
            .thenReturn(List.of(new DiagnosticoFrecuenteDTO("Psicología", "Ansiedad", 5L)));
        
        // Simulamos que el Utils/Generador responde con los bytes
        when(pdfGenerator.generarReportePdf(any(ReporteTopDiagnosticosDTO.class)))
            .thenReturn(pdfEsperado);

        // Act
        byte[] resultadoPdf = reporteService.exportarTopDiagnosticosPdf(semestre, anio);

        // Assert
        assertNotNull(resultadoPdf);
        assertEquals(pdfEsperado, resultadoPdf);
        
        // Verificamos que el componente PDF haya sido llamado exactamente una vez
        verify(pdfGenerator, times(1)).generarReportePdf(any(ReporteTopDiagnosticosDTO.class));
    }
}