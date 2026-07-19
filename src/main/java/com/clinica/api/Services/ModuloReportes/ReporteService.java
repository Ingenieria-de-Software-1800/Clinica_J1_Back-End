package com.clinica.api.Services.ModuloReportes;

import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;

public interface ReporteService {

    ReporteMensualResponseDTO generarReporteMensual(int mes, int anio);

}
