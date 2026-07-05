
package com.clinica.api.DTO.ModuloExpedientes;

import java.time.LocalDate;

import lombok.Builder;
import lombok.Data;



@Data
@Builder //Facilita el mapeo de campos
public class ConstanciaIncapacidadDTO {

    private String tituloDocumento;

    private LocalDate fechaEmision;

    // Datos del Estudiante
    private String pacienteNombreCompleto;
    private String numeroCuenta;
    private String carrera;

    // Datos Clínicos (Criterio 2)
    private String diagnosticoOficial;
    private Integer diasReposo;
    private LocalDate fechaReincorporacion; // Calculada: fechaConsulta + diasReposo

    // Datos de Autorización (Criterio 3)
    private String medicoNombreCompleto;
    private String especialidadMedico;
}
