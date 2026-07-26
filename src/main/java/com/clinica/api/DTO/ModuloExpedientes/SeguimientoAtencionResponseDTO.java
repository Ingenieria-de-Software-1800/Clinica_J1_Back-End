package com.clinica.api.DTO.ModuloExpedientes;

import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeguimientoAtencionResponseDTO {

    private UUID idAtencion;
    private UUID idConsultaOrigen;
    private String nombrePaciente;
    private LocalDate fechaAtencion;
    private String observacion;
    


}
