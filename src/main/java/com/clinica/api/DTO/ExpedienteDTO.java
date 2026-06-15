package com.clinica.api.DTO;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExpedienteDTO {

    @NotBlank(message = "El número de cuenta del estudiante es obligatorio.")
    private String numeroCuenta;

    @NotNull(message = "Debe seleccionar un tipo de sangre válido.")
    private UUID idTipoSangre;

    // Alergias es opcional, por lo que no requiere validación
    private String alergias;

}
