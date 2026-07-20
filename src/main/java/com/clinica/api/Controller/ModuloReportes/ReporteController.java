package com.clinica.api.Controller.ModuloReportes;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloReportes.ReporteMensualResponseDTO;
import com.clinica.api.Services.ModuloReportes.Estrategias.ExportadorReporteFactory;
import com.clinica.api.Services.ModuloReportes.Estrategias.ExportadorReporteStrategy;
import com.clinica.api.Services.ModuloReportes.ReporteServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Modulo Reportes", description = "API para la generación y exportación de reportes estadísticos para la administración.")
public class ReporteController {

    private final ReporteServiceImpl reporteService;
    private final ExportadorReporteFactory exportadorFactory;

    // 1. Endpoint para ver en pantalla (JSON)
    @Operation(
        summary = "Obtener estadísticas de consultas mensuales",
        description = "Calcula y devuelve el total de atenciones médicas agrupadas por área (General, Odontología, Psicología) para un mes específico. Requiere rol ADMINISTRADOR.",
        security = @SecurityRequirement(name = "bearerAuth"), // Exige el candadito de JWT
        responses = {
            @ApiResponse(responseCode = "200", description = "Reporte generado correctamente", 
                         content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReporteMensualResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado (Token faltante o inválido)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (No tiene permisos de Administrador)", content = @Content)
        }
    )

    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR')")
    @GetMapping("/consultas-mensual")
    public ResponseEntity<ReporteMensualResponseDTO> verReporte(
            @RequestParam int mes, 
            @RequestParam int anio) {
        return ResponseEntity.ok(reporteService.generarReporteMensual(mes, anio));
    }

    // 2. Endpoint para descargar el archivo (PDF o EXCEL)

    @Operation(
        summary = "Exportar reporte mensual (PDF/EXCEL)",
        description = "Genera un archivo físico descargable con el reporte estadístico del mes seleccionado. Soporta formatos 'PDF' y 'EXCEL'.",
        security = @SecurityRequirement(name = "bearerAuth"), // Exige el candadito de JWT
        responses = {
            @ApiResponse(responseCode = "200", description = "Archivo generado y listo para descarga"),
            @ApiResponse(responseCode = "400", description = "El formato solicitado no es válido o no está soportado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acceso denegado", content = @Content)
        }
    )
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR')")
    @GetMapping("/consultas-mensual/exportar")
    public ResponseEntity<byte[]> exportarReporte(
            @RequestParam int mes, 
            @RequestParam int anio,
            @RequestParam String formato) { // "PDF" o "EXCEL"

        // Obtenemos los datos limpios
        ReporteMensualResponseDTO data = reporteService.generarReporteMensual(mes, anio);
        
        // Seleccionamos la estrategia en tiempo de ejecución
        ExportadorReporteStrategy estrategia = exportadorFactory.obtenerEstrategia(formato);
        byte[] archivoFisico = estrategia.exportarDatos(data);

        // Configuramos las cabeceras HTTP según el formato
        String mediaType = formato.equalsIgnoreCase("PDF") ? MediaType.APPLICATION_PDF_VALUE : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        String extension = formato.equalsIgnoreCase("PDF") ? ".pdf" : ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Reporte_Consultas_" + mes + "_" + anio + extension)
                .contentType(MediaType.parseMediaType(mediaType))
                .body(archivoFisico);
    }
}
