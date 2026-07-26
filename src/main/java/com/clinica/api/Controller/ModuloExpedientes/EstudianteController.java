package com.clinica.api.Controller.ModuloExpedientes;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

import com.clinica.api.DTO.ModuloExpedientes.EstudianteAuthDTO;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
@Tag(name = "Modulo Estudiantes", description = "Búsqueda de estudiantes y perfil del estudiante autenticado.")
public class EstudianteController {
    private final EstudianteRepository estudianteRepository;
    private final ExpedienteRepository expedienteRepository;

    @Operation(
        summary = "Buscar estudiante por número de cuenta",
        description = "Retorna los datos del estudiante que corresponden al número de cuenta indicado.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estudiante encontrado"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "404", description = "No se encontró estudiante con esa cuenta", content = @Content)
    })
    @GetMapping("/buscar/{noCuenta}")
    public ResponseEntity<EstudiantesModel> buscarPorCuenta(
            @Parameter(description = "Número de cuenta del estudiante") @PathVariable String noCuenta) {
        EstudiantesModel estudiante = estudianteRepository.findByNoCuenta(noCuenta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró estudiante con esa cuenta."));
        return ResponseEntity.ok(estudiante);
    }

    @Operation(
        summary = "Obtener mi perfil de estudiante",
        description = "Devuelve el perfil (y expediente asociado, si existe) del estudiante actualmente autenticado, según el correo institucional del token JWT.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Perfil obtenido correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "404", description = "El usuario autenticado no tiene un perfil de estudiante asociado", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<?> obtenerMiPerfilEstudiante(Principal principal) {
        try {
            String correoUsuario = principal.getName();

            EstudiantesModel estudiante = estudianteRepository.findByUsuario_CorreoInstitucional(correoUsuario)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "No se encontró un perfil de estudiante asociado a este usuario."));

            ExpedienteModel expediente = expedienteRepository.findByEstudiante_Idestudiante(estudiante.getIdestudiante());

            String nombreCompleto = estudiante.getPersona().getPrimerNombre() + " "
                    + estudiante.getPersona().getPrimerApellido();

            EstudianteAuthDTO miPerfil = new EstudianteAuthDTO(
                    estudiante.getIdestudiante(),
                    expediente != null ? expediente.getIdexpediente() : null,
                    nombreCompleto,
                    estudiante.getNoCuenta());

            return ResponseEntity.ok(miPerfil);

        } catch (EntityNotFoundException e) {
            // Si el token es válido pero pertenece a un recepcionista/admin/médico, 404
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
}