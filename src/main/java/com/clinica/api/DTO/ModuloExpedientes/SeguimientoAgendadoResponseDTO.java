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
public class SeguimientoAgendadoResponseDTO {


//se usa para la otra visata de alertas

    private UUID idCita;
    private String nombrePaciente;
    private String numeroCuenta;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private String estadoCita;
}
