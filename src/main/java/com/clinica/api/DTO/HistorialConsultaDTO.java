package com.clinica.api.DTO;


import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialConsultaDTO {
    private UUID idConsulta;
    private LocalDate fecha;
    private String areaAtencion;
    private String diagnostico;
    private String nombreMedico;
}
