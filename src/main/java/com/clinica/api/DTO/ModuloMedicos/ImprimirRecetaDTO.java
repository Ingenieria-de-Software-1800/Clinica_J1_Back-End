package com.clinica.api.DTO.ModuloMedicos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImprimirRecetaDTO {
    
    private String nombreClinica;
    private String direccionClinica;
    private String telefonoClinica;

    private String nombrePaciente;
    private String noCuentaPaciente;

    private String nombreMedico;
    private String especialidadMedico;

    private UUID idConsulta;
    private LocalDate fechaEmision;

    private boolean tieneReceta;
    private String notaClinica;

    private List<ImprimirMedicamentosDTO> medicamentos;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImprimirMedicamentosDTO {
        private String nombre;
        private BigDecimal cantidad;
        private String unidad;
        private String dosis;
    }
}
