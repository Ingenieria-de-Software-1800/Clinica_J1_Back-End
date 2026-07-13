package com.clinica.api.Controller.ModuloUsuarios;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloUsuarios.ActualizarContactoDTO;
import com.clinica.api.DTO.ModuloUsuarios.RegistroCompletoDTO;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Services.ModuloUsuarios.EmpleadoService;
import com.clinica.api.Services.ModuloUsuarios.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final EmpleadoService empleadoService;

    @PostMapping("/registro")
    public ResponseEntity<UsuarioModel> registrarUsuarioCompleto(
            @Valid @RequestBody RegistroCompletoDTO dto, 
            Authentication auth) { 
        
        // El Escudo Defensivo
        if (auth == null || !auth.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("Acceso denegado: No enviaste el token.");
        }

        // Extracción directa del rol
        String rolOperador = auth.getAuthorities().iterator().next().getAuthority(); 
                
        // Procesamiento limpio
        UsuarioModel nuevoUsuario = usuarioService.RegistrarPerfilCompleto(dto, rolOperador);
        return new ResponseEntity<>(nuevoUsuario, HttpStatus.CREATED);
    }


    @GetMapping("/obtener")
    public ResponseEntity<List<UsuarioModel>> listarCentros() {
        return ResponseEntity.ok(usuarioService.obtenerTodosLosUsuarios());
    }


    @GetMapping("/empleados")
    public ResponseEntity<List<EmpleadoModel>> obtenerTodosLosUsuarios(){
        List<EmpleadoModel> empleados = empleadoService.obtenerTodosLosUsuarios();
        return ResponseEntity.status(HttpStatus.OK).body(empleados);
    }

    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PatchMapping("/{idUsuario}/estado")
    public ResponseEntity<String> alternarEstadoCuenta(@PathVariable UUID idUsuario) {
        
        usuarioService.alternarEstadoCuenta(idUsuario);
        return ResponseEntity.ok("El estado de la cuenta ha sido actualizado correctamente.");
    }


    @PreAuthorize("hasAnyAuthority('RECEPCIONISTA','ADMINISTRADOR')")
    @PatchMapping("/estudiantes/{idEstudiante}/contacto")
    public ResponseEntity<String> actualizarContactoEstudiante(
            @PathVariable UUID idEstudiante,
            @Valid @RequestBody ActualizarContactoDTO dto) {

        usuarioService.actualizarContactoEstudiante(idEstudiante, dto);
        return ResponseEntity.ok("Datos de contacto actualizados exitosamente");
    }

}