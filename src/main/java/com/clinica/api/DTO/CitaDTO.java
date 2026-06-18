package com.clinica.api.DTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaDTO {


    @NotNull(message = "El id del estudiante es obligatorio")
    private UUID idEstudiante;

    @NotNull(message = "El id del médico es obligatorio")
    private UUID idMedico;

    // @Future garantiza que no se agende en fechas pasadas.
    @NotNull(message = "La fecha es obligatoria")
    @Future(message = "La fecha debe ser mayor a hoy")
    private LocalDate fecha;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horainicio;

    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horafin;

}
