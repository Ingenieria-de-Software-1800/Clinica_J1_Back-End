package com.clinica.api.DTO.ModuloExpedientes;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtenderAlertaRequestDTO {

    @Size(max = 300, message = "La observacion no debe tener mas de 300 caracteres")
    private String observacion;
}