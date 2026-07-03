package com.clinica.api.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;




@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecetaDTO {

    @NotNull(message = "Debe elegir al menos un medicamento")
    @Valid
    private List<MedicamentoDTO> medicamentos;

}
