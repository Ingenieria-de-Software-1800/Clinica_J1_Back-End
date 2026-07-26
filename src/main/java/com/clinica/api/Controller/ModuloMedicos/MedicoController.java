package com.clinica.api.Controller.ModuloMedicos;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.ObtenerMedicoDTO;
import com.clinica.api.Services.ModuloMedicos.MedicoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/medicos")
@RequiredArgsConstructor
@Tag(name = "Modulo Médicos", description = "Catálogo de médicos y perfil del médico autenticado.")
public class MedicoController {

    private final MedicoService medicoService;

    @Operation(
        summary = "Listar médicos",
        description = "Retorna el catálogo completo de médicos registrados, usado por ejemplo al agendar una cita.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Lista de médicos obtenida correctamente (puede ser vacía)")
    @GetMapping
    public ResponseEntity<List<ObtenerMedicoDTO>> obtenerMedicos() {
        // Devuelve HTTP 200 OK con la lista de médicos. 
        // Si no hay médicos registrados, devolverá un JSON de lista vacía [].
        List<ObtenerMedicoDTO> medicos = medicoService.obtenerTodosLosMedicos();
        return ResponseEntity.ok(medicos);
    }

    @Operation(
        summary = "Obtener mi perfil de médico",
        description = "Devuelve el perfil del médico actualmente autenticado, resuelto a partir del correo institucional en el token JWT.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Perfil obtenido correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "404", description = "El usuario autenticado no tiene un perfil de médico asociado", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<?> obtenerMiPerfilMedico(java.security.Principal principal) {
        try {
            // principal.getName() contiene el "subject" del JWT, que en tu sistema es el correoInstitucional
            String correoUsuario = principal.getName(); 
            
            com.clinica.api.DTO.ModuloMedicos.MedicoAuthDTO miPerfil = medicoService.obtenerPerfilMedicoAutenticado(correoUsuario);
            return ResponseEntity.ok(miPerfil);
            
        } catch (jakarta.persistence.EntityNotFoundException e) {
            // Si el usuario es, por ejemplo, un estudiante o recepcionista y entra aquí, le dará 404
            return new ResponseEntity<>(e.getMessage(), org.springframework.http.HttpStatus.NOT_FOUND);
        }
    }
}