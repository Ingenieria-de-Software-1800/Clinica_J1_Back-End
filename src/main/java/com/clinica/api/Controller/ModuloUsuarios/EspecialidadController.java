package com.clinica.api.Controller.ModuloUsuarios;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloUsuarios.EspecialidadDTO;
import com.clinica.api.Services.ModuloUsuarios.EspecialidadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/especialidades")
@RequiredArgsConstructor
@Tag(name = "Modulo Usuarios", description = "Gestión de usuarios, cargos, especialidades y roles del personal (HU-34).")
public class EspecialidadController {

    private final EspecialidadService especialidadService;

    @Operation(
        summary = "Listar especialidades médicas",
        description = "Retorna el catálogo de especialidades médicas, usado al registrar o editar el perfil de un médico.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Catálogo de especialidades obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<EspecialidadDTO>> listarEspecialidades() {
        return ResponseEntity.ok(especialidadService.obtenerTodas());
    }
}