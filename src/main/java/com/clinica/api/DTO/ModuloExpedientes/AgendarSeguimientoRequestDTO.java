package com.clinica.api.DTO.ModuloExpedientes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgendarSeguimientoRequestDTO {

    private UUID idConsultaOrigen; // PARA TRAER ID DE ESTUDIANTE Y MEDICO

    private LocalDate fecha;

    private LocalTime horaInicio;

    private LocalTime horaFin;

}
