package com.clinica.api.DTO.ModuloExpedientes;

import java.util.UUID;

import lombok.Data;

@Data
public class TipoSangreDTO {
    private UUID idTipoSangre;
    private String tipoSangre; // Ej: "O+", "A-"
}