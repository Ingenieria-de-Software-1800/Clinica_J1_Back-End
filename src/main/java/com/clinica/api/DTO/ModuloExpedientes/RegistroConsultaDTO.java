package com.clinica.api.DTO.ModuloExpedientes;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//aqui entran los datos para registrar consulta

@Data
@NoArgsConstructor  
@AllArgsConstructor
public class RegistroConsultaDTO {

    @NotNull(message = "El ID del expediente es obligatorio")
    private UUID idExpediente;

    @NotNull(message = "El ID de la cita es obligatorio")
    private UUID idCita;

    @NotBlank(message = "El campo o área de atención es obligatorio")
    private String campo;

    @NotBlank(message = "El diagnóstico no puede estar vacío")
    private String diagnostico;

    @Min(value=0, message="Los dias de reposo no pueden ser negativos")
    private Integer diasReposo;
}
