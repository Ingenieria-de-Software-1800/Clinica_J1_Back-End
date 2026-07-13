package com.clinica.api.DTO.ModuloExpedientes;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InformacionResponseDTO {

    private UUID idEstudianteInformacion;
    private BigDecimal estatura;
    private BigDecimal peso;
    private Boolean diabetes;
    private String nombreEts;
}
