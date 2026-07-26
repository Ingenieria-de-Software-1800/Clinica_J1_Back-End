package com.clinica.api.Controller.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO;
import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO;
import com.clinica.api.DTO.ModuloExpedientes.InformacionResponseDTO;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Services.ModuloExpedientes.EstudianteInformacionService;
import com.clinica.api.Services.ModuloExpedientes.ExpedienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/expedientes")
@RequiredArgsConstructor
@Tag(name = "Modulo Expedientes", description = "Gestión y búsqueda avanzada de expedientes médicos.")
public class ExpedienteController {

    private final ExpedienteService expedienteService;
    private final EstudianteInformacionService informacionService;

    @Operation(
        summary = "Crear expediente clínico",
        description = "Registra un nuevo expediente clínico para un estudiante.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Expediente creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('MEDICO', 'ADMINISTRADOR', 'DOCTORES')")
    @PostMapping
    public ResponseEntity<ExpedienteModel> crearExpediente(@Valid @RequestBody ExpedienteDTO dto) {
        ExpedienteModel nuevoExpediente = expedienteService.registrarExpediente(dto);
        return new ResponseEntity<>(nuevoExpediente, HttpStatus.CREATED);
    }

    @Operation(
        summary = "Buscar expediente por número de cuenta",
        description = "Búsqueda rápida y exacta de un expediente clínico por número de cuenta del estudiante (HU-02).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Expediente encontrado"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Expediente no encontrado", content = @Content)
    })
    @GetMapping("/buscar/{numeroCuenta}")
    public ResponseEntity<ExpedienteModel> buscarExpediente(
            @Parameter(description = "Número de cuenta del estudiante") @PathVariable String numeroCuenta) {
        ExpedienteModel expediente = expedienteService.buscarPorCuenta(numeroCuenta);
        return ResponseEntity.ok(expediente);
    }

    @Operation(
        summary = "Buscar expedientes por nombre",
        description = "Búsqueda rápida por coincidencia parcial del nombre del estudiante (HU-02).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Búsqueda ejecutada correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content)
    })
    @GetMapping("/buscar/nombre/{termino}")
    public ResponseEntity<List<ExpedienteModel>> buscarPorNombre(
            @Parameter(description = "Término de búsqueda (nombre o parte de él)") @PathVariable String termino) {
        List<ExpedienteModel> expedientes = expedienteService.buscarPorNombre(termino);
        return ResponseEntity.ok(expedientes);
    }

    @Operation(
        summary = "Actualizar tipo de sangre",
        description = "Actualiza el tipo de sangre registrado en el expediente de un estudiante.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tipo de sangre actualizado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Expediente no encontrado", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('MEDICO', 'ADMINISTRADOR', 'DOCTORES')")
    @PatchMapping("/{idExpediente}/tipo-sangre")
    public ResponseEntity<?> actualizarTipoSangre(
            @Parameter(description = "ID del expediente") @PathVariable UUID idExpediente,
            @Valid @RequestBody ActualizarTipoSangreDTO dto) {

        try {
            expedienteService.actualizarTipoSangre(idExpediente, dto);
            return ResponseEntity.ok(
                java.util.Map.of(
                    "mensaje", "Tipo de sangre actualizado correctamente",
                    "idTipoSangre", dto.getIdTipoSangre()
                )
            );
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<>(
                java.util.Map.of("error", e.getMessage()),
                HttpStatus.NOT_FOUND
            );
        }
    }

    @Operation(
        summary = "Actualizar información clínica del expediente",
        description = "Actualiza métricas físicas/clínicas asociadas al expediente (peso, alergias, ETS, etc., según AtencionMedicaDTO).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Información actualizada correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Expediente no encontrado", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('MEDICO', 'ADMINISTRADOR', 'DOCTORES')")
    @PatchMapping("/{idExpediente}/informacion")
    public ResponseEntity<InformacionResponseDTO> actualizarInformacion(
            @Parameter(description = "ID del expediente") @PathVariable UUID idExpediente,
            @RequestBody AtencionMedicaDTO dto) {

        InformacionResponseDTO response = informacionService.actualizarMetricasPorExpediente(idExpediente, dto);
        return ResponseEntity.ok(response);
    }
}