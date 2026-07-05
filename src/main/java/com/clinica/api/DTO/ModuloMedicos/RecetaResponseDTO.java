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
public class RecetaResponseDTO {

    private UUID idreceta;
    private UUID idConsulta;
    private UUID idMedico;
    private UUID idEstudiante;
    private LocalDate fechaEmision;
    private List<MedicamentoRecetaDTO> medicamentos;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MedicamentoRecetaDTO {
        private UUID idMedicamento;
        private String nombre;
        private String dosis;
        private BigDecimal cantidad;
    }
}
