package com.clinica.api.DTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.clinica.api.Models.CitaModel.EstadoCita;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaDTO2 {

    private UUID idCita;
    private UUID idEstudiante;
    private String nombrePaciente;
    private String noCuenta;
    private UUID idMedico;
    private String nombreMedico;
    private LocalDate fecha;
    private LocalTime horainicio;
    private LocalTime horafin;
    private EstadoCita estadoCita;
}
