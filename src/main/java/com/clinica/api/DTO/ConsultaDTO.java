package com.clinica.api.DTO;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//aqui entran los datos para registrar consulta

@Data
@NoArgsConstructor  
@AllArgsConstructor
public class ConsultaDTO {

    @NotNull(message = "El campo id del estudiante es obligatorio")
    private UUID idEstudiante;

    private String sintomas;

    @NotBlank(message = "El campo diagnostico es obligatorio")
    private String diagnostico;

    @NotBlank(message = "El campo tratamiento es obligatorio")
    private String tratamiento;
}
