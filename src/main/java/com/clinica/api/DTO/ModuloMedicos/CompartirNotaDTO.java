package com.clinica.api.DTO.ModuloMedicos;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CompartirNotaDTO {
    @NotNull(message = "El ID de la nota es obligatorio")
    private UUID idNota;

    @NotNull(message = "El ID del médico destino es obligatorio")
    private UUID idMedicoDestino;
}