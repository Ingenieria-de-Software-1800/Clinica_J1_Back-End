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

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reportes/diagnosticos")
@RequiredArgsConstructor
public class ReporteDiagnosticosController {

    private final ReporteDiagnosticosServiceImpl reporteService;

    // Endpoint para pintar la gráfica/tabla en el Front-End
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @GetMapping("/top-frecuentes")
    public ResponseEntity<ReporteTopDiagnosticosDTO> verTopDiagnosticos(
            @RequestParam int semestre, 
            @RequestParam int anio) {
        
        return ResponseEntity.ok(reporteService.obtenerTopDiagnosticosPorSemestre(semestre, anio));
    }

    // Endpoint para exportar y descargar el PDF
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @GetMapping("/top-frecuentes/exportar/pdf")
    public ResponseEntity<Resource> descargarPdfTopDiagnosticos(
            @RequestParam int semestre, 
            @RequestParam int anio) {
        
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
