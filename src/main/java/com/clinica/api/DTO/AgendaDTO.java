package com.clinica.api.DTO;


import java.time.LocalTime;
import java.util.UUID;

import com.clinica.api.Models.CitaModel.EstadoCita;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgendaDTO {

    private UUID idCita;
    private LocalTime hora;
    private String nombrePaciente;
    private String numeroCuenta;
    private EstadoCita estadoCita;

     
}
