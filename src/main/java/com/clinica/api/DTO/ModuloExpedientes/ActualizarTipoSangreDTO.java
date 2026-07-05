package com.clinica.api.DTO.ModuloExpedientes;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarTipoSangreDTO {
    
    @NotNull(message = "El ID del nuevo tipo de sangre es obligatorio.")
    private UUID idTipoSangre;
    
}