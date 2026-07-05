package com.clinica.api.DTO.ModuloMedicos;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicoAuthDTO {
    private UUID idMedico;
    private String nombreCompleto;
}