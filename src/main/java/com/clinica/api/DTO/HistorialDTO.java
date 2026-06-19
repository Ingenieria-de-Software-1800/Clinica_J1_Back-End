package com.clinica.api.DTO;


import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor

public class HistorialDTO {







//DTO de salida para el historial clínico de un paciente
    private UUID idConsulta;

    private LocalDateTime fechaHoraConsulta;

    private String areaAtencion;

    private String diagnostico;

    private String nombreMedico;

}
