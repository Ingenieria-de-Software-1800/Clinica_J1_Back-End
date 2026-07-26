package com.clinica.api.Controller.ModuloUsuarios;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Services.ModuloUsuarios.RolService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Modulo Usuarios", description = "Gestión de usuarios, cargos, especialidades y roles del personal (HU-34).")
public class RolController {

    private final RolService rolService;

    @Operation(
        summary = "Listar roles permitidos para asignar",
        description = "Retorna el catálogo de roles que el usuario autenticado tiene permitido asignar al crear personal (varía según el rol de quien opera).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Catálogo de roles obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<RolModel>> listarRoles(Authentication auth) {
        // La Capa Web maneja el framework de seguridad
        String rolOperador = (auth != null && auth.isAuthenticated()) 
                ? auth.getAuthorities().iterator().next().getAuthority() 
                : "ANONYMOUS";
                
        // Delega a la Capa de Negocio usando Java puro
        return ResponseEntity.ok(rolService.obtenerRolesPermitidos(rolOperador));
    }
}