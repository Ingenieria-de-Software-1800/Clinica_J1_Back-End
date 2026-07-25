package com.clinica.api.DTO.ModuloReportes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteTopDiagnosticosDTO {
    private int semestre;
    private int anio;
    private List<DiagnosticoFrecuenteDTO> diagnosticos;
}