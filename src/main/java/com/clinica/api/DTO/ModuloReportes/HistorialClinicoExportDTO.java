package com.clinica.api.DTO.ModuloReportes;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HistorialClinicoExportDTO {
    // Encabezado
    private String nombreCompleto;
    private String numeroCuenta;
    private String centroUniversitario;
    private String fechaGeneracion;

    // Datos del Expediente
    private String alergias;
    private String tipoSangre;
    private String estatura;
    private String peso;

    // Listas de registros
    private List<ConsultaExportDTO> consultas;
    private List<RecetaExportDTO> recetas;
    private List<NotaPsicologicaExportDTO> notasPsicologicas;

    @Data
    @Builder
    public static class ConsultaExportDTO {
        private String fecha;
        private String diagnostico;
        private Integer diasReposo;
    }

    @Data
    @Builder
    public static class RecetaExportDTO {
        private String fecha;
        private String medico;
        private String medicamentosDetalle;
    }

    @Data
    @Builder
    public static class NotaPsicologicaExportDTO {
        private String fecha;
        private String contenido;
        private String psicologo;
    }
}