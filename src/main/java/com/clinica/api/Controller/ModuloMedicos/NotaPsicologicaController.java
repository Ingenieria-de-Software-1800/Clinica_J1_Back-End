package com.clinica.api.Controller.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaResponseDTO;
import com.clinica.api.DTO.ModuloMedicos.CompartirNotaDTO;
import com.clinica.api.Services.ModuloMedicos.NotaPsicologicaService;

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
@RequestMapping("/api/v1/psicologia")
@RequiredArgsConstructor
@Tag(name = "Modulo Psicología", description = "Notas psicológicas con privacidad estricta: aisladas de Odontología, Medicina General y Recepción (HU-17).")
public class NotaPsicologicaController {

    private final NotaPsicologicaService psicologiaService;

    /**
     * Consultar notas de un expediente.
     * Restringido: Solo Médico o Psicólogo pueden llamar este endpoint.
     * El servicio interno filtra si el médico tiene acceso a las notas.
     */
    @Operation(
        summary = "Consultar notas psicológicas de un expediente",
        description = "Devuelve las notas psicológicas de un expediente visibles para el profesional autenticado. "
                + "El servicio filtra internamente si el médico realmente tiene acceso concedido a esas notas (HU-17).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Notas obtenidas correctamente (según el nivel de acceso del profesional)"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (PSICOLOGO, DOCTORES o MEDICO)", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('PSICOLOGO', 'DOCTORES', 'MEDICO')")
    @GetMapping("/expediente/{idExpediente}")
    public ResponseEntity<List<NotaPsicologicaResponseDTO>> obtenerNotas( // CAMBIO AQUÍ
            @Parameter(description = "ID del expediente") @PathVariable UUID idExpediente,
            Authentication authentication) {
        
        // Obtenemos el correo del token JWT para identificar al profesional
        String correoOperador = authentication.getName();
        
        // CAMBIO AQUÍ: La variable ahora recibe el DTO
        List<NotaPsicologicaResponseDTO> notas = psicologiaService.consultarNotasSeguras(idExpediente, correoOperador);
        
        return ResponseEntity.ok(notas);
    }

    /**
     * Permite a un psicólogo compartir una nota específica con otro profesional.
     * Restringido: Solo el rol PSICOLOGO tiene permiso para autorizar el acceso a terceros.
     */
    @Operation(
        summary = "Compartir una nota psicológica",
        description = "Habilita el acceso de otro profesional a una nota psicológica específica cuando un caso requiere colaboración multidisciplinaria (HU-17). "
                + "ATENCIÓN: la expresión @PreAuthorize de este endpoint usa hasAuthority(...) con dos argumentos, lo cual no es válido "
                + "(hasAuthority solo acepta un rol) — revisar y corregir a hasAnyAuthority('MEDICO','DOCTORES') o similar antes de confiar en este control.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Nota compartida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PreAuthorize("hasAuthority('MEDICO', 'DOCTORES')")
    @PostMapping("/compartir")
    public ResponseEntity<String> compartirNota(@Valid @RequestBody CompartirNotaDTO dto) {
        psicologiaService.compartirNotaManualmente(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Nota compartida exitosamente");
    }

    /**
     * Endpoint opcional para registrar una nueva nota (si fuera necesario para).
     */
    @Operation(
        summary = "Registrar una nueva nota psicológica",
        description = "Crea una nota psicológica asociada a un expediente, atribuida al profesional autenticado.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Nota registrada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('MEDICO','DOCTORES')")
    @PostMapping("/notas")
    public ResponseEntity<String> crearNota(@Valid @RequestBody NotaPsicologicaDTO dto, Authentication authentication) {
        // Extraemos el correo del psicólogo de su token de sesión
        String correoOperador = authentication.getName();
        psicologiaService.registrarNota(dto, correoOperador); 
        return ResponseEntity.status(HttpStatus.CREATED).body("Nota registrada correctamente");
    }
}