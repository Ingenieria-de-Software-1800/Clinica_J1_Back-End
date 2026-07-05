package com.clinica.api.DTO.ModuloExpedientes;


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

    // --- NUEVAS BANDERAS PARA EL FRONTEND ---
    private Integer diasReposo;
    private boolean tieneReceta;
}
