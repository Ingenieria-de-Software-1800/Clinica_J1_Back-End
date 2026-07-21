package com.clinica.api.DTO.ModuloExpedientes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloMedicos.MedicamentoDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AtencionMedicaDTO {

    @NotNull(message = "El ID del expediente es obligatorio.")
    private UUID idExpediente;

    @NotNull(message = "El ID de la cita es obligatorio.")
    private UUID idCita;

    @NotBlank(message = "El área/campo de atención es obligatorio.")
    //RECORDAR MODIFICAR EL FRONT
    @Pattern(
        regexp = "^(Medicina General|Odontología|Nutrición|Terapia Funcional|Psicología)$", 
        message = "El área indicada no es válida. Opciones permitidas: General, Odontología, Nutrición, Terapia Funcional."
    )
    private String campo;

    @NotBlank(message = "Debe registrar los síntomas del paciente.")
    private String sintomas;

    @NotBlank(message = "El diagnóstico es un campo obligatorio.")
    private String diagnostico;

    @NotBlank(message = "Debe indicar el tratamiento a seguir.")
    private String tratamiento;


    @Min(value = 0, message = "Los días de reposo no pueden ser negativos")
    private Integer diasReposo;

    
    private BigDecimal estatura;

    
    private BigDecimal peso;

    
    private Boolean diabetes;

    private UUID idets;

    @Valid
    private List<MedicamentoDTO> medicamentos;

    //HU-19 
    private Boolean requiereSeguimiento;

    private LocalDate fechaSeguimiento;
    //HU-19

}
