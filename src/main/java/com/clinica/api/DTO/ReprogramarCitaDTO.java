package com.clinica.api.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import jakarta.validation.constraints.NotNull;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReprogramarCitaDTO {

    @NotNull(message = "El ID del medico es obligatorio")
    private UUID idMedico;

    @NotNull(message = "La nueva fecha es obligatoria")
    private LocalDate nuevaFecha;

    @NotNull(message = "La nueva hora de inicio es obligatoria")
    private LocalTime nuevaHoraInicio;

    @NotNull(message = "La nueva hora de fin es obligatoria")
    private LocalTime nuevaHoraFin;

    @NotNull(message = "El nuevo estado de la cita es obligatorio")
    private UUID idEstadoCita;


}
