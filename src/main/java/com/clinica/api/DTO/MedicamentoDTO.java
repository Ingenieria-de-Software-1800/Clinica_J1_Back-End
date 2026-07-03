package com.clinica.api.DTO;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class MedicamentoDTO {
    @NotBlank(message = "El nombre del medicamento no puede estar vacío")
    private String nombre;
    
    @NotBlank(message = "La Dosis no debe estar vacia")
    private String dosis;

    @DecimalMin(value = "0.01", message = "la cantidad debe ser mayor que cero")
    private BigDecimal cantidad;


}
