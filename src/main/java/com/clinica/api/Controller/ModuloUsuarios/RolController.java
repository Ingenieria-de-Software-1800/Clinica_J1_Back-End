package com.clinica.api.Controller.ModuloUsuarios;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Services.ModuloUsuarios.RolService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolController {

    private final RolService rolService;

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
