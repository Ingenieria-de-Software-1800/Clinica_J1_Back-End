package com.clinica.api;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloReportes.ReporteAreaDTO;
import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Services.ModuloReportes.ReporteServiceImpl;

@ExtendWith(MockitoExtension.class)
public class ReporteServiceImplTest {

    @Mock
    private ConsultaRepository consultaRepository;

    @InjectMocks
    private ReporteServiceImpl reporteService;

    @Test
    @DisplayName("Debe agrupar las consultas y calcular el total correctamente cuando existen datos")
    void generarReporteMensual_ConDatos_CalculaCorrectamente() {
        // 1. Arrange (Preparar los datos simulados que devolvería la BD)
        int mes = 7;
        int anio = 2026;
        
        List<Object[]> datosSimulados = new ArrayList<>();
        // Recordar: [0] es el nombre del campo, [1] es la cantidad (Long)
        datosSimulados.add(new Object[]{"General", 15L});
        datosSimulados.add(new Object[]{"Odontología", 8L});
        datosSimulados.add(new Object[]{"Psicología", 5L});
        // Simulamos un error de tipeo que el sistema debería ignorar o manejar (opcional)
        datosSimulados.add(new Object[]{"Nutrición", 2L}); 

        when(consultaRepository.contarConsultasPorCampoYMes(mes, anio)).thenReturn(datosSimulados);

        // 2. Act (Ejecutar el método a probar)
        ReporteMensualResponseDTO resultado = reporteService.generarReporteMensual(mes, anio);

        // 3. Assert (Verificar que las matemáticas y el mapeo son exactos)
        assertNotNull(resultado);
        assertEquals(mes, resultado.getMes());
        assertEquals(anio, resultado.getAnio());
        
        // Verifica que se haya calculado el gran total (15 + 8 + 5 = 28. Nutrición no lo sumamos en nuestra lógica actual)
        assertEquals(28L, resultado.getTotalConsultas()); 
        
        // Verifica que el mapa devolvió exactamente las 3 áreas requeridas
        assertEquals(3, resultado.getDetallesPorArea().size());

        // Extraer los valores para afirmar individualmente
        Long totalMedica = buscarValorPorArea(resultado.getDetallesPorArea(), "Médica (General)");
        Long totalOdonto = buscarValorPorArea(resultado.getDetallesPorArea(), "Odontológica");
        Long totalPsico = buscarValorPorArea(resultado.getDetallesPorArea(), "Psicológica");

        assertEquals(15L, totalMedica);
        assertEquals(8L, totalOdonto);
        assertEquals(5L, totalPsico);

        // Verifica que el repositorio fue llamado exactamente una vez con esos parámetros
        verify(consultaRepository).contarConsultasPorCampoYMes(mes, anio);
    }

    @Test
    @DisplayName("Criterio de Aceptación: Debe devolver áreas en CERO cuando no hay registros en el mes")
    void generarReporteMensual_SinDatos_DevuelveCeros() {
        // 1. Arrange (Simulamos un mes sin consultas)
        int mes = 12;
        int anio = 2026;
        
        when(consultaRepository.contarConsultasPorCampoYMes(mes, anio)).thenReturn(new ArrayList<>());

        // 2. Act
        ReporteMensualResponseDTO resultado = reporteService.generarReporteMensual(mes, anio);

        // 3. Assert (Debe cumplir el Criterio de Aceptación de la HU-35 al pie de la letra)
        assertNotNull(resultado);
        assertEquals(0L, resultado.getTotalConsultas()); // Gran total debe ser 0
        assertEquals(3, resultado.getDetallesPorArea().size()); // Las áreas no deben omitirse
        
        for (ReporteAreaDTO area : resultado.getDetallesPorArea()) {
            assertEquals(0L, area.getCantidad(), "El área " + area.getArea() + " no está en cero.");
        }
    }

    // Método auxiliar (Helper) para buscar en la lista dentro de los tests
    private Long buscarValorPorArea(List<ReporteAreaDTO> lista, String nombreArea) {
        return lista.stream()
                .filter(dto -> dto.getArea().equals(nombreArea))
                .findFirst()
                .map(ReporteAreaDTO::getCantidad)
                .orElse(-1L); // Devuelve -1 si no la encuentra, haciendo fallar el test
    }
}