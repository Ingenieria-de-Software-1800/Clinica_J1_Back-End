package com.clinica.api.DTO;


import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialConsultaDTO {
    private LocalDate fecha;
    private String areaAtencion;
    private String diagnostico;
    private String nombreMedico;
}
