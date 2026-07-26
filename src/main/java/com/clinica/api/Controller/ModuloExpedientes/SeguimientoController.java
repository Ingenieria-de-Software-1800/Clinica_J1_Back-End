package com.clinica.api.Controller.ModuloExpedientes;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.AgendarSeguimientoRequestDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoAgendadoResponseDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoResponseDTO;
import com.clinica.api.Services.ModuloExpedientes.SeguimientoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/seguimientos")
@RequiredArgsConstructor
@Tag(name = "Modulo Seguimientos", description = "Bandeja de seguimientos pendientes y agendamiento de citas de control (HU-19).")
public class SeguimientoController {

    private final SeguimientoService seguimientoService;

    //PERMISOS DE AUTORIZACION
    //ENDPOINT PARA OBTENER LA BANDEJA DE SEGUIMIENTOS PENDIENTES
    @Operation(
        summary = "Obtener bandeja de seguimientos pendientes",
        description = "Lista los pacientes que un médico marcó como \"requiere seguimiento\" y que aún no tienen cita agendada (HU-19).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Bandeja obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('RECEPCIONISTA','MEDICO', 'ADMINISTRADOR')")
    @GetMapping("/pendientes")
    public ResponseEntity<List<SeguimientoResponseDTO>> obtenerSeguimientosPendientes(){
        return ResponseEntity.ok(seguimientoService.obtenerSeguimientosPendientes());
    }

    @Operation(
        summary = "Agendar cita de seguimiento",
        description = "Agenda la cita de control para un paciente en seguimiento, reutilizando el médico original de la consulta (HU-19).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cita de seguimiento agendada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o el horario ya no está disponible", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('RECEPCIONISTA', 'ADMINISTRADOR')")
    @PostMapping("/agendar")
    public ResponseEntity<Map<String, Object>> agendarSeguimiento(@Valid @RequestBody AgendarSeguimientoRequestDTO dto) {
        
        // El controlador orquesta la llamada al servicio
        UUID idNuevaCita = seguimientoService.agendarCitaDeSeguimiento(dto);
        
        // El controlador maneja el formato y los mensajes de presentación
        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "mensaje", "Cita de seguimiento agendada correctamente con éxito.",
                "idCita", idNuevaCita
            )
        );
    }

    @Operation(
        summary = "Obtener mis seguimientos ya agendados",
        description = "Lista las citas de seguimiento (pasadas y futuras, sin contar canceladas) del médico autenticado, ya con cita agendada.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('MEDICO', 'DOCTORES', 'PSICOLOGO', 'ODONTOLOGO')")
    @GetMapping("/agendados")
    public ResponseEntity<List<SeguimientoAgendadoResponseDTO>> obtenerSeguimientosAgendados(Principal principal) {
        return ResponseEntity.ok(seguimientoService.obtenerSeguimientosAgendados(principal.getName()));
    }

}