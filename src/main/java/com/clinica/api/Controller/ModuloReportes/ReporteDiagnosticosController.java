package com.clinica.api.Controller.ModuloReportes;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloReportes.ReporteTopDiagnosticosDTO;
import com.clinica.api.Services.ModuloReportes.ReporteDiagnosticosServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reportes/diagnosticos")
@RequiredArgsConstructor
@Tag(name = "Modulo Reportes", description = "API para la generación y exportación de reportes estadísticos para la administración.")
public class ReporteDiagnosticosController {

    private final ReporteDiagnosticosServiceImpl reporteService;

    // Endpoint para pintar la gráfica/tabla en el Front-End
    @Operation(
        summary = "Top 10 diagnósticos más frecuentes",
        description = "Retorna los 10 diagnósticos más comunes agrupados por categoría para un semestre y año dados (HU-35).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reporte generado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo ADMINISTRADOR)", content = @Content)
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @GetMapping("/top-frecuentes")
    public ResponseEntity<ReporteTopDiagnosticosDTO> verTopDiagnosticos(
            @Parameter(description = "Semestre a consultar (1 o 2)", required = true) @RequestParam int semestre,
            @Parameter(description = "Año a consultar", required = true) @RequestParam int anio) {
        
        return ResponseEntity.ok(reporteService.obtenerTopDiagnosticosPorSemestre(semestre, anio));
    }

    // Endpoint para exportar y descargar el PDF
    @Operation(
        summary = "Exportar Top 10 diagnósticos a PDF",
        description = "Genera y descarga un PDF con el gráfico y la tabla de los diagnósticos más frecuentes del semestre indicado (HU-35).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "PDF generado correctamente",
                     content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE)),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo ADMINISTRADOR)", content = @Content)
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @GetMapping("/top-frecuentes/exportar/pdf")
    public ResponseEntity<Resource> descargarPdfTopDiagnosticos(
            @Parameter(description = "Semestre a exportar (1 o 2)", required = true) @RequestParam int semestre,
            @Parameter(description = "Año a exportar", required = true) @RequestParam int anio) {
        
        byte[] pdfBytes = reporteService.exportarTopDiagnosticosPdf(semestre, anio);
        ByteArrayResource resource = new ByteArrayResource(pdfBytes);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, 
            String.format("attachment; filename=Top_Diagnosticos_S%d_%d.pdf", semestre, anio));

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfBytes.length)
                .body(resource);
    }
}