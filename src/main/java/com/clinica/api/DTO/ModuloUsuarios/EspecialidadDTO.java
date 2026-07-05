package com.clinica.api.DTO.ModuloUsuarios;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EspecialidadDTO {
    private UUID idEspecialidad;
    private String nombreEspecialidad;
}