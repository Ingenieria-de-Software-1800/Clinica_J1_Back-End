package com.clinica.api.DTO.ModuloExpedientes;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotaPsicologicaDTO {
    //nuevo campo para relacion con cita
    @NotNull(message = "El ID de la cita es obligatorio")
    private UUID idCita;

    @NotNull(message = "El ID del expediente es obligatorio")
    private UUID idExpediente;
    
    @NotBlank(message = "El contenido de la nota no puede estar vacío")
    private String contenido;
}
