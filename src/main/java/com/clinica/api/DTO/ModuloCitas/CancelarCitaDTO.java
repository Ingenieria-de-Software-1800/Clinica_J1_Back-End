package com.clinica.api.DTO.ModuloCitas;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CancelarCitaDTO {

    @NotBlank
    private String motivo;
}
