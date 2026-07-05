package com.clinica.api.DTO.ModuloExpedientes;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpedienteDTO {

    @NotNull(message = "El ID del estudiante es obligatorio.")
    private UUID idEstudiante;

    private UUID idTipoSangre;

    // Alergias es opcional, por lo que no requiere validación
    private String alergias;

}
