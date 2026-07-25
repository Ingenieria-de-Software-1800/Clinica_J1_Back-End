package com.clinica.api.Services.ModuloReportes;


import com.clinica.api.DTO.ModuloReportes.ReporteTopDiagnosticosDTO;

public interface ReporteDiagnosticosService {

    /**
     * Obtiene el reporte de los 10 diagnósticos más frecuentes en un semestre determinado.
     */
    ReporteTopDiagnosticosDTO obtenerTopDiagnosticosPorSemestre(int semestre, int anio);

    /**
     * Exporta el reporte de diagnósticos frecuentes a un arreglo de bytes (PDF).
     */
    byte[] exportarTopDiagnosticosPdf(int semestre, int anio);
}
