package com.clinica.api.Controller.ModuloAuditoria;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloAuditoria.AuditoriaLogResponseDTO;
import com.clinica.api.Models.Enums.AuditoriaEnum;
import com.clinica.api.Services.ModuloAuditoria.AuditoriaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor

//@PreAuthorize("hasAuthority('ADMINISTRADOR')")
@Tag(name = "Módulo Auditoría", description = "Consulta y exportación del log inmutable de accesos (Shadow Tracking, HU-40).")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @Operation(
        summary = "Listar log de auditoría con filtros",
        description = "Retorna, paginado, el historial inalterable de lecturas/ediciones/creaciones sobre expedientes y consultas. "
                + "Diseñado para el rol ADMINISTRADOR (verificar estado de @PreAuthorize antes de confiar en este control en producción).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de resultados de auditoría obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado (token faltante o inválido)", content = @Content)
    })
    @GetMapping
    public ResponseEntity<Page<AuditoriaLogResponseDTO>> listarAuditoria(
            @Parameter(description = "Filtra por correo o nombre de usuario (coincidencia parcial)")
            @RequestParam(required = false) String usuario,
            @Parameter(description = "Fecha inicial del rango (inclusive), formato ISO yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final del rango (inclusive), formato ISO yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Tipo de acción a filtrar (LECTURA, CREACION, EDICION)")
            @RequestParam(required = false) AuditoriaEnum accion,
            @Parameter(description = "Número de página (base 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de registros por página")
            @RequestParam(defaultValue = "20") int size) {

        Page<AuditoriaLogResponseDTO> resultado = auditoriaService.buscarPorFiltros(
                usuario, desde, hasta, accion, PageRequest.of(page, size));
        return ResponseEntity.ok(resultado);
    }

    @Operation(
        summary = "Exportar log de auditoría a CSV",
        description = "Genera un archivo CSV descargable con los registros de auditoría que cumplan los filtros indicados, "
                + "útil como evidencia para oficiales de cumplimiento.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Archivo CSV generado correctamente",
                     content = @Content(mediaType = "text/csv")),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content)
    })
    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportarAuditoria(
            @Parameter(description = "Filtra por correo o nombre de usuario (coincidencia parcial)")
            @RequestParam(required = false) String usuario,
            @Parameter(description = "Fecha inicial del rango (inclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final del rango (inclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Tipo de acción a filtrar")
            @RequestParam(required = false) AuditoriaEnum accion) {

        byte[] csv = auditoriaService.exportarCsv(usuario, desde, hasta, accion);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"auditoria.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}