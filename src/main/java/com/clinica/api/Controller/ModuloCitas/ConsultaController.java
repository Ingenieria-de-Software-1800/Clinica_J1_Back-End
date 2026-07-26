package com.clinica.api.Controller.ModuloCitas;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.HistorialConsultaDTO;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Services.ModuloExpedientes.ConsultaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/consultas")
@RequiredArgsConstructor
@Tag(name = "Modulo Consultas", description = "Registro y consulta del historial clínico de atenciones médicas y odontológicas.")
public class ConsultaController {

    private final ConsultaService consultaService;

    @Operation(
        summary = "Registrar atención médica",
        description = "Registra síntomas, diagnóstico y tratamiento de una consulta clínica. Puede incluir marca de \"requiere seguimiento\" (HU-04, HU-16, HU-19).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Consulta guardada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo MEDICO/DOCTORES)", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('DOCTORES', 'MEDICO')")
    @PostMapping("/atencion")
    public ResponseEntity<java.util.Map<String, Object>> registrarAtencionMedica(@Valid @RequestBody AtencionMedicaDTO dto) {
        
        ConsultaModel consultaGuardada = consultaService.registrarAtencionMedica(dto);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(
            java.util.Map.of(
                "mensaje", "Consulta guardada exitosamente",
                "idConsulta", consultaGuardada.getIdConsultas() 
            )
        );
    }

    @Operation(
        summary = "Obtener historial clínico de un paciente",
        description = "Devuelve la línea de tiempo de consultas de un expediente, de la más reciente a la más antigua (HU-03).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial obtenido correctamente (puede ser una lista vacía)"),
        @ApiResponse(responseCode = "400", description = "ID de expediente inválido", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content)
    })
    @GetMapping("/{idExpediente}/historial")
    public ResponseEntity<?> obtenerHistorialPaciente(
            @Parameter(description = "ID del expediente del paciente") @PathVariable java.util.UUID idExpediente) {
        try {
            List<HistorialConsultaDTO> historial = consultaService.obtenerHistorialClinico(idExpediente);
            
            // Retorna HTTP 200 OK. 
            // Si la lista está vacía ([]), el Front-End mostrará el mensaje del Criterio 2.
            return ResponseEntity.ok(historial);
            
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), org.springframework.http.HttpStatus.BAD_REQUEST);
        }
    }

}