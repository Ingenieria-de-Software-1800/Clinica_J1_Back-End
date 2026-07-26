package com.clinica.api.Controller.ModuloExpedientes;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.AlertaSeguimientoResponseDTO;
import com.clinica.api.DTO.ModuloExpedientes.AtenderAlertaRequestDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoAtencionResponseDTO;
import com.clinica.api.Services.ModuloExpedientes.AlertaSeguimientoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * HU-30: Panel de alertas de seguimiento del MÉDICO.
 * este orquesta la bandeja personal de alertas del médico autenticado, no el
 * agendamiento de citas de seguimiento.
 */
@RestController
@RequestMapping("/api/seguimientos/alertas")
@RequiredArgsConstructor
@Tag(name = "Modulo Seguimientos", description = "Alertas de pacientes atrasados y bandeja de seguimientos pendientes (HU-19, HU-30).")
public class AlertaSeguimientoController {

    private final AlertaSeguimientoService alertaSeguimientoService;

    // PANEL DEL MÉDICO: alertas activas de SUS pacientes (según el token).
    @Operation(
        summary = "Obtener mis alertas de seguimiento",
        description = "Devuelve las alertas activas de pacientes atrasados del médico autenticado (según el token JWT) (HU-30).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alertas obtenidas correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo MEDICO)", content = @Content)
    })
    @PreAuthorize("hasAuthority('MEDICO')")
    @GetMapping
    public ResponseEntity<List<AlertaSeguimientoResponseDTO>> obtenerMisAlertas(Principal principal) {
        return ResponseEntity.ok(
                alertaSeguimientoService.obtenerAlertasActivas(principal.getName())
        );
    }

    // MARCAR COMO ATENDIDA: registra la atención (no borra el histórico del seguimiento).
    // El cuerpo es opcional; permite adjuntar una observación de la gestión.
    @Operation(
        summary = "Marcar alerta como atendida",
        description = "Registra que el médico ya gestionó el atraso del paciente, ocultando la alerta de su panel sin borrar el historial (HU-30).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alerta marcada como atendida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo MEDICO)", content = @Content),
        @ApiResponse(responseCode = "404", description = "Alerta/consulta de origen no encontrada", content = @Content)
    })
    @PreAuthorize("hasAuthority('MEDICO')")
    @PatchMapping("/{idConsultaOrigen}/atender")
    public ResponseEntity<Map<String, Object>> marcarComoAtendida(
        @Parameter(description = "ID de la consulta que originó el seguimiento") @PathVariable UUID idConsultaOrigen,
        @Valid @RequestBody(required = false) AtenderAlertaRequestDTO body, Principal principal) {

        String observacion = (body != null) ? body.getObservacion() : null;

        alertaSeguimientoService.marcarAlertaComoAtendida(idConsultaOrigen, principal.getName(), observacion);

        return ResponseEntity.ok(
            Map.of(
                "mensaje", "Alerta marcada como atendida correctamente.",
                "idConsultaOrigen", idConsultaOrigen
                )
        );
    }

    // HISTORIAL: alertas que este médico ya marcó como atendidas, con su observación.
    @Operation(
        summary = "Historial de alertas atendidas",
        description = "Devuelve las alertas de seguimiento que el médico autenticado ya marcó como atendidas, con la observación registrada en cada caso, ordenadas de la más reciente a la más antigua.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial obtenido correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo MEDICO)", content = @Content)
    })
    @PreAuthorize("hasAuthority('MEDICO')")
    @GetMapping("/historial")
    public ResponseEntity<List<SeguimientoAtencionResponseDTO>> obtenerHistorial(Principal principal) {
        return ResponseEntity.ok(
                alertaSeguimientoService.obtenerHistorialAtenciones(principal.getName())
        );
    }
}