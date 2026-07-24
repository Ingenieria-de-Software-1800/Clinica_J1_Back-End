package com.clinica.api.Controller.ModuloExpedientes;

import java.io.ByteArrayInputStream;
import java.util.UUID;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Services.ModuloExpedientes.ExportacionHistorialService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/expedientes")
@RequiredArgsConstructor
@Tag(name = "Modulo Expedientes", description = "Operaciones de exportación y gestión.")
public class ExportacionExpedienteController {

    private final ExportacionHistorialService exportacionService;

    @Operation(summary = "Exportar Historial Clínico", description = "Genera un PDF con todo el expediente del estudiante (HU-34).")
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR','MEDICO','DOCTORES')") // Seguridad de acceso
    @GetMapping("/{idEstudiante}/exportar/pdf")
    public ResponseEntity<InputStreamResource> exportarHistorialPdf(@PathVariable UUID idEstudiante) {
        
        ByteArrayInputStream bais = exportacionService.exportarPdfPorEstudiante(idEstudiante);

        HttpHeaders headers = new HttpHeaders();
        // El atributo 'attachment' fuerza la descarga, y 'filename' le da un nombre predeterminado
        headers.add("Content-Disposition", "attachment; filename=Historial_Clinico_" + idEstudiante.toString().substring(0,8) + ".pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bais));
    }
}