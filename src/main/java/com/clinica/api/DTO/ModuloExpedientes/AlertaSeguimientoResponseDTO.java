package com.clinica.api.DTO.ModuloExpedientes;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertaSeguimientoResponseDTO {

    private UUID idConsultaOrigen;
    private UUID idEstudiante;

    private String nombrePaciente;
    private String numeroCuentaString;

    private UUID idMedico;
    private String nombreMedico;
    

    private LocalDate fechaProxima;
    private long diasAtraso;
    private String diagnosticoPrevio;
    
}
