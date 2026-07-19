package com.clinica.api.Services.ModuloReportes.Estrategias;

import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;

public interface ExportadorReporteStrategy {
    byte[] exportarDatos(ReporteMensualResponseDTO reporteData);
    String obtenerTipoFormato(); //PDF O EXCEL
}
