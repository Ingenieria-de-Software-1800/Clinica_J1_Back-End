package com.clinica.api.DTO.ModuloMedicos;

import java.time.LocalTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgendaDiariaDTO {
    private UUID idCita;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String nombrePaciente;
    private String numeroCuenta;
    private String estadoCita;
    private boolean esSeguimiento;
    
    //private UUID idConsultaOrigen;
}