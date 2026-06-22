package com.clinica.api.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CancelarCitaDTO {

    @NotBlank
    private String motivo;
}
