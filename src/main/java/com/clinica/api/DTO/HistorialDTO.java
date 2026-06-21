package com.clinica.api.DTO;


import java.time.LocalDate;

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
