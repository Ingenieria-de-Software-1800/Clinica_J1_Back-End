package com.clinica.api.DTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CitaDTO {

    @NotNull(message = "El ID del estudiante es obligatorio")
    private UUID idEstudiante;

    @NotNull(message = "El ID del médico/profesional es obligatorio")
    private UUID idMedico;

    @NotNull(message = "La fecha de la cita es obligatoria")
    private LocalDate fecha;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horaFin;

    @NotNull(message = "El estado inicial de la cita es obligatorio")
    private UUID idEstadoCita;
}
