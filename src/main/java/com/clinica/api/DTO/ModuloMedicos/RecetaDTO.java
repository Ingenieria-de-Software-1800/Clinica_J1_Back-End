package com.clinica.api.DTO.ModuloMedicos;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;




@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecetaDTO {

    @NotNull(message = "Debe elegir al menos un medicamento")
    @Valid
    private List<MedicamentoDTO> medicamentos;

}
