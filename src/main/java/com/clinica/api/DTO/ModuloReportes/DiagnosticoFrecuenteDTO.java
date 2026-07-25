package com.clinica.api.DTO.ModuloReportes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosticoFrecuenteDTO {
    private String categoria;
    private String diagnostico;
    private Long frecuencia; // Long porque las funciones COUNT() de JPA devuelven Long
}
