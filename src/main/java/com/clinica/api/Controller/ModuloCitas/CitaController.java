package com.clinica.api.Controller.ModuloCitas;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaResponseDTO;
import com.clinica.api.DTO.ModuloMedicos.AgendaDiariaDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Services.ModuloCitas.CitaService;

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
@RequestMapping("/api/citas")
@RequiredArgsConstructor
@Tag(name = "Modulo Citas", description = "Gestión de Citas y agenda de medicos.")
public class CitaController {

    private final CitaService citaService;

    @Operation(
        summary = "Agendar una nueva cita",
        description = "Crea una cita para un estudiante con un médico disponible. Verifica que el horario no choque con otra cita ya agendada (HU-37).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cita agendada con éxito"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o el horario ya no está disponible", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content)
    })
    @PostMapping("/agendar")
    public ResponseEntity<Map<String, Object>> agendarCita(@Valid @RequestBody CitaDTO dto) {

        CitaModel citaAgendada = citaService.agendarCita(dto);
        
        // Retorno seguro y exacto para el Front-End
        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "mensaje", "Cita agendada con éxito",
                "id", citaAgendada.getIdcita()
            )
        );
    }

    @Operation(
        summary = "Obtener agenda diaria de un médico",
        description = "Devuelve la lista de citas programadas de un médico para una fecha dada (por defecto, hoy) (HU-06).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Agenda obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content)
    })
    @GetMapping("/medico/{idMedico}/agenda")
    public ResponseEntity<List<AgendaDiariaDTO>> obtenerAgendaDelMedico(
            @Parameter(description = "ID del médico") @PathVariable UUID idMedico,
            @Parameter(description = "Fecha a consultar (por defecto, la fecha actual)")
            @RequestParam(required = false) LocalDate fecha) {
        
        LocalDate fechaConsulta = (fecha != null) ? fecha : LocalDate.now();
        List<AgendaDiariaDTO> agenda = citaService.obtenerAgendaDiaria(idMedico, fechaConsulta);
        
        return ResponseEntity.ok(agenda);
    }

    @Operation(
        summary = "Cancelar una cita",
        description = "Cancela una cita existente indicando el motivo. El horario queda liberado inmediatamente (HU-10).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cita cancelada con éxito"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
    })
    @PatchMapping("/{idCita}/cancelar")
    public ResponseEntity<Map<String, Object>> cancelarCita(
            @Parameter(description = "ID de la cita a cancelar") @PathVariable UUID idCita,
            @Valid @RequestBody CancelarCitaDTO dto) { 
            
        CitaModel citaCancelada = citaService.cancelarCita(idCita, dto);
        
        // Incluimos la llave "estado" extrayéndola de manera segura
        return ResponseEntity.ok(
            Map.of(
                "mensaje", "Cita cancelada con éxito",
                "id", citaCancelada.getIdcita(),
                "estado", citaCancelada.getEstadoCita() != null ? citaCancelada.getEstadoCita().getEstado() : "Cancelada"
            )
        );
    }

    

    @Operation(
        summary = "Listar citas de un estudiante",
        description = "Retorna las citas asociadas a un expediente de estudiante (pantalla \"Mis Citas\", HU-37).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Citas obtenidas correctamente"),
        @ApiResponse(responseCode = "204", description = "El estudiante no tiene citas registradas", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content)
    })
    @GetMapping("/estudiante/{idExpediente}")
    public ResponseEntity<List<CitaResponseDTO>> abtenerCitaExpediente (
            @Parameter(description = "ID del expediente del estudiante") @PathVariable UUID idExpediente) {
        List<CitaResponseDTO> citas = citaService.obtenerCitasPorExpediente(idExpediente);
        
        if (citas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
            return ResponseEntity.ok(citas);
    }
}