package com.clinica.api.DTO.ModuloMedicos;


import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObtenerMedicoDTO {
    private UUID idMedico;
    private String nombreCompleto;
    private String especialidad;
    private String horarioAtencion; // Ej: "08:00 - 16:00"
}