package com.clinica.api.DTO;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialDTO {


    LocalDate fecha;
    String areaAtencion;
    String diagnostico;
    String nombreMedico;

}
