package com.clinica.api.Controller.ModuloMedicos;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.ConstanciaIncapacidadDTO;
import com.clinica.api.Services.ModuloExpedientes.DocumentoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/documentos")
@RequiredArgsConstructor
@Tag(name = "Modulo Documentos Médicos", description = "Generación de constancias de incapacidad e impresión de documentos clínicos (HU-21, HU-22).")
public class DocumentoMedicoController {

    private final DocumentoService documentoService;

    /**
     * Endpoint para obtener los datos de la constancia de incapacidad.
     * Criterio de Aceptación: Acceso habilitado para Médico y Recepción.
     */
    @Operation(
        summary = "Obtener constancia de incapacidad",
        description = "Devuelve los datos necesarios para imprimir la constancia oficial de incapacidad/reposo asociada a una consulta (HU-21).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Constancia obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (MEDICO, DOCTORES o RECEPCIONISTA)", content = @Content),
        @ApiResponse(responseCode = "404", description = "Consulta no encontrada o sin incapacidad registrada", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('DOCTORES', 'MEDICO', 'RECEPCIONISTA')")
    @GetMapping("/incapacidad/{idConsulta}")
    public ResponseEntity<ConstanciaIncapacidadDTO> obtenerConstanciaIncapacidad(
            @Parameter(description = "ID de la consulta") @PathVariable UUID idConsulta) {
        ConstanciaIncapacidadDTO constancia = documentoService.generarConstanciaIncapacidadDTO(idConsulta);
        return ResponseEntity.ok(constancia);
    }
}