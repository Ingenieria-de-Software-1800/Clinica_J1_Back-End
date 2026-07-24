package com.clinica.api.DTO.ModuloExpedientes;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudianteAuthDTO {

    private UUID idEstudiante;
    private UUID idExpediente;
    private String nombreCompleto;
    private String noCuenta;

}
