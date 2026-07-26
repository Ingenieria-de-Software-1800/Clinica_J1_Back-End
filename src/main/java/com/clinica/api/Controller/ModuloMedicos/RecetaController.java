package com.clinica.api.Controller.ModuloMedicos;

import java.security.Principal;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.RecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaResponseDTO;
import com.clinica.api.Services.ModuloMedicos.RecetaService;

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
@RequestMapping("/api/recetas/consultas")
@RequiredArgsConstructor
@Tag(name = "Modulo Recetas", description = "Registro de recetas médicas asociadas a una consulta (HU-16).")
public class RecetaController {

    private final RecetaService recetaService;

    @Operation(
        summary = "Crear receta médica",
        description = "Registra los medicamentos recetados en una consulta clínica, atribuidos al médico autenticado (HU-16).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Receta creada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo MEDICO)", content = @Content),
        @ApiResponse(responseCode = "404", description = "Consulta no encontrada", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('MEDICO')")
    @PostMapping("/{idConsulta}/receta")
    public ResponseEntity<RecetaResponseDTO> crearReceta(
            @Parameter(description = "ID de la consulta") @PathVariable UUID idConsulta,
            @Valid @RequestBody RecetaDTO dto,
            Principal principal) {
        RecetaResponseDTO responseDTO = recetaService.crearReceta(idConsulta, dto, principal.getName());
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }
}