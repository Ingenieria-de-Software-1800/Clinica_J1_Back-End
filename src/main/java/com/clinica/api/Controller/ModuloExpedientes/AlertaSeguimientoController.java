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
import com.clinica.api.Services.ModuloExpedientes.AlertaSeguimientoService;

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
public class AlertaSeguimientoController {

    private final AlertaSeguimientoService alertaSeguimientoService;

    // PANEL DEL MÉDICO: alertas activas de SUS pacientes (según el token).
    @PreAuthorize("hasAuthority('MEDICO')")
    @GetMapping
    public ResponseEntity<List<AlertaSeguimientoResponseDTO>> obtenerMisAlertas(Principal principal) {
        return ResponseEntity.ok(
                alertaSeguimientoService.obtenerAlertasActivas(principal.getName())
        );
    }

    // MARCAR COMO ATENDIDA: registra la atención (no borra el histórico del seguimiento).
    // El cuerpo es opcional; permite adjuntar una observación de la gestión.
    @PreAuthorize("hasAuthority('MEDICO')")
    @PatchMapping("/{idConsultaOrigen}/atender")
    public ResponseEntity<Map<String, Object>> marcarComoAtendida(@PathVariable UUID idConsultaOrigen,
        @Valid @RequestBody(required = false) AtenderAlertaRequestDTO body,Principal principal) {

        String observacion = (body != null) ? body.getObservacion() : null;

        alertaSeguimientoService.marcarAlertaComoAtendida(idConsultaOrigen, principal.getName(), observacion);

        return ResponseEntity.ok(
            Map.of(
                "mensaje", "Alerta marcada como atendida correctamente.",
                "idConsultaOrigen", idConsultaOrigen
                )
        );
    }
}