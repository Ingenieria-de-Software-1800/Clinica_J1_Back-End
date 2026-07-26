package com.clinica.api.DTO.ModuloCitas;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CitaResponseDTO {
    
    private UUID idCita;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private String estado;
    private String nombreMedico;
}