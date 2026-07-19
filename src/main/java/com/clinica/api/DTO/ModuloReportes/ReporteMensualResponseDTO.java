package com.clinica.api.DTO.ModuloReportes;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReporteMensualResponseDTO {
    private int mes;
    private int anio;
    private Long totalConsultas;
    private List<ReporteAreaDTO> detallesPorArea;

}
