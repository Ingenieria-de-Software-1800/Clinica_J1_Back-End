package com.clinica.api.DTO.ModuloExpedientes;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaResponseDTO {
    private UUID idConsulta;
    private String mensaje;
}