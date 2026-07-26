package com.clinica.api.Controller.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.Services.ModuloMedicos.HorarioMedicoService;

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
@RequestMapping("/api/v1/medicos/{idMedico}/horarios")
@RequiredArgsConstructor
@Tag(name = "Modulo Horarios Médicos", description = "Configuración y consulta de turnos y disponibilidad de los médicos (HU-18).")
public class HorarioMedicoController {

    private final HorarioMedicoService horarioService;

    /**
     * Criterio 1: Administrador configura cuadricula semanal
     */
    @Operation(
        summary = "Configurar cuadrícula de horarios de un médico",
        description = "Define la hora de inicio y fin de cada día de la semana para un médico (soporta turnos nocturnos). "
                + "El sistema rechaza horarios que se solapen en el mismo día (HU-18).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Horarios configurados correctamente"),
        @ApiResponse(responseCode = "400", description = "Bloques de horario inválidos o solapados", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo ADMINISTRADOR)", content = @Content)
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PostMapping
    public ResponseEntity<String> configurarHorarios(
            @Parameter(description = "ID del médico") @PathVariable UUID idMedico,
            @Valid @RequestBody List<HorarioBloqueDTO> bloques) {
        
        horarioService.configurarCuadricula(idMedico, bloques);
        return ResponseEntity.ok("Horarios configurados correctamente.");
    }


    /**
     * Endpoint GET: Devuelve la cuadrícula de horarios configurada para el médico.
     * Útil para que el frontend pinte los horarios actuales antes de editarlos.
     */
    @Operation(
        summary = "Obtener cuadrícula de horarios de un médico",
        description = "Devuelve la configuración actual de horarios del médico, usada para prellenar el formulario de edición.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cuadrícula obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo ADMINISTRADOR)", content = @Content)
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @GetMapping
    public ResponseEntity<List<HorarioBloqueDTO>> obtenerHorarios(
            @Parameter(description = "ID del médico") @PathVariable UUID idMedico) {
        List<HorarioBloqueDTO> cuadricula = horarioService.obtenerCuadricula(idMedico);
        return ResponseEntity.ok(cuadricula);
    }


    /**
     * Endpoint GET: Disponibilidad del médico para una fecha específica.
     * El frontend consulta esto al agendar una cita para mostrar las horas libres.
     * Ahora el estudiante puede ver la disponibilidad del medico.
     */
    @Operation(
        summary = "Consultar disponibilidad de un médico en una fecha",
        description = "Devuelve los bloques de horario disponibles de un médico para una fecha específica, usado al agendar una cita.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Disponibilidad obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'RECEPCIONISTA', 'ESTUDIANTE')")
    @GetMapping("/disponibilidad")
    public ResponseEntity<List<HorarioBloqueDTO>> obtenerDisponibilidad(
            @Parameter(description = "ID del médico") @PathVariable UUID idMedico,
            @Parameter(description = "Fecha a consultar, formato ISO yyyy-MM-dd", required = true)
            @org.springframework.web.bind.annotation.RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate fecha) {

        List<HorarioBloqueDTO> disponibilidad = horarioService.obtenerDisponibilidad(idMedico, fecha);
        return ResponseEntity.ok(disponibilidad);
    }
}