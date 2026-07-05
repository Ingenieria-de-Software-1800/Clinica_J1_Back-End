package com.clinica.api.DTO.ModuloExpedientes;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaDTO2 {

private UUID idconsulta;
private UUID idEstudiante;
private String nombrePaciente;
private String sintomas;
private String diagnostico;
private String tratamiento;


private LocalDateTime fechaHoraConsulta;

}
