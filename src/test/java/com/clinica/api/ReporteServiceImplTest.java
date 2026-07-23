package com.clinica.api;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloReportes.ReporteAreaDTO;
import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Services.ModuloReportes.ReporteServiceImpl;

@ExtendWith(MockitoExtension.class)
class ReporteServiceImplTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @InjectMocks
    private ReporteServiceImpl reporteService;

    @Test
    void generarReporteMensual_ConDatosEnLasTresAreas_CalculaTotalesCorrectamente() {
        int mes = 6;
        int anio = 2026;

        List<Object[]> filas = List.of(
                new Object[] { "Médica (General)", 5L },
                new Object[] { "Odontologica", 3L },
                new Object[] { "Psicologica", 2L });

        when(consultaRepository.contarConsultasPorCampoYMes(mes, anio)).thenReturn(filas);

        ReporteMensualResponseDTO reporte = reporteService.generarReporteMensual(mes, anio);

        assertNotNull(reporte);
        assertEquals(mes, reporte.getMes());
        assertEquals(anio, reporte.getAnio());
        assertEquals(10L, reporte.getTotalConsultas());
        assertEquals(3, reporte.getDetallesPorArea().size());

        ReporteAreaDTO areaGeneral = reporte.getDetallesPorArea().get(0);
        assertEquals("Médica (General)", areaGeneral.getArea());
        assertEquals(5L, areaGeneral.getCantidad());

        verify(consultaRepository).contarConsultasPorCampoYMes(mes, anio);
    }

    @Test
    void generarReporteMensual_SinConsultasEnElMes_DevuelveLasTresAreasEnCero() {
        int mes = 1;
        int anio = 2026;

        when(consultaRepository.contarConsultasPorCampoYMes(mes, anio)).thenReturn(List.of());

        ReporteMensualResponseDTO reporte = reporteService.generarReporteMensual(mes, anio);

        assertEquals(0L, reporte.getTotalConsultas());
        assertEquals(3, reporte.getDetallesPorArea().size());
        reporte.getDetallesPorArea().forEach(area -> assertEquals(0L, area.getCantidad()));
    }

    @Test
    void generarReporteMensual_CampoEnMinusculasOMayusculas_SeAgrupaIgual() {
        int mes = 3;
        int anio = 2026;

        List<Object[]> filas = List.of(
                new Object[] { "medicina general", 4L },
                new Object[] { "ODONTOLOGICA", 1L });

        when(consultaRepository.contarConsultasPorCampoYMes(mes, anio)).thenReturn(filas);

        ReporteMensualResponseDTO reporte = reporteService.generarReporteMensual(mes, anio);

        ReporteAreaDTO general = reporte.getDetallesPorArea().stream()
                .filter(a -> a.getArea().equals("Médica (General)"))
                .findFirst().orElseThrow();
        ReporteAreaDTO odontologia = reporte.getDetallesPorArea().stream()
                .filter(a -> a.getArea().equals("Odontológica"))
                .findFirst().orElseThrow();

        assertEquals(4L, general.getCantidad());
        assertEquals(1L, odontologia.getCantidad());
        assertEquals(5L, reporte.getTotalConsultas());
    }

    @Test
    void generarReporteMensual_CampoDesconocido_NoSeContabilizaEnNingunArea() {
        int mes = 8;
        int anio = 2026;

        List<Object[]> filas = List.<Object[]>of(new Object[] { "Nutrición", 7L });

        when(consultaRepository.contarConsultasPorCampoYMes(mes, anio)).thenReturn(filas);

        ReporteMensualResponseDTO reporte = reporteService.generarReporteMensual(mes, anio);

        assertEquals(0L, reporte.getTotalConsultas());
        reporte.getDetallesPorArea().forEach(area -> assertEquals(0L, area.getCantidad()));
    }
}