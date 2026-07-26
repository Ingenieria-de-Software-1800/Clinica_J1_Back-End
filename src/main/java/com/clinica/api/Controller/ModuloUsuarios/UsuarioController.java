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
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Modulo Usuarios", description = "Gestión de usuarios, cargos, especialidades y roles del personal (HU-34).")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final EmpleadoService empleadoService;

    @Operation(
        summary = "Registrar usuario y perfil completo",
        description = "Crea la cuenta de acceso (usuario + rol) junto con el perfil de persona/empleado correspondiente. "
                + "Esta ruta está marcada como pública en la configuración de seguridad (permitAll), pero el propio controlador "
                + "exige un token autenticado antes de continuar (HU-34).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o correo ya registrado", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado (falta token)", content = @Content)
    })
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


    @Operation(
        summary = "Listar todos los usuarios",
        description = "Retorna el catálogo completo de cuentas de usuario del sistema.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Lista de usuarios obtenida correctamente")
    @GetMapping("/obtener")
    public ResponseEntity<List<UsuarioModel>> listarCentros() {
        return ResponseEntity.ok(usuarioService.obtenerTodosLosUsuarios());
    }


    @Operation(
        summary = "Listar todos los empleados",
        description = "Retorna el catálogo completo de empleados (personal clínico, recepción, administración), usado en la pantalla de Gestión de Usuarios.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Lista de empleados obtenida correctamente")
    @GetMapping("/empleados")
    public ResponseEntity<List<EmpleadoModel>> obtenerTodosLosUsuarios(){
        List<EmpleadoModel> empleados = empleadoService.obtenerTodosLosUsuarios();
        return ResponseEntity.status(HttpStatus.OK).body(empleados);
    }

    @Operation(
        summary = "Activar/desactivar cuenta de empleado",
        description = "Alterna el estado (Activo/Inactivo) de la cuenta de un empleado. Los registros históricos del empleado se conservan (soft delete, HU-34).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado de la cuenta actualizado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (solo ADMINISTRADOR)", content = @Content),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PatchMapping("/{idUsuario}/estado")
    public ResponseEntity<String> alternarEstadoCuenta(
            @Parameter(description = "ID del usuario") @PathVariable UUID idUsuario) {
        
        usuarioService.alternarEstadoCuenta(idUsuario);
        return ResponseEntity.ok("El estado de la cuenta ha sido actualizado correctamente.");
    }


    @Operation(
        summary = "Actualizar contacto de un estudiante",
        description = "Actualiza el teléfono y/o correo electrónico de contacto de un estudiante. No permite dejar el teléfono vacío ni un correo inválido.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Datos de contacto actualizados exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos (teléfono vacío o correo con formato incorrecto)", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "403", description = "Rol sin permiso (RECEPCIONISTA o ADMINISTRADOR)", content = @Content),
        @ApiResponse(responseCode = "404", description = "Estudiante no encontrado", content = @Content)
    })
    @PreAuthorize("hasAnyAuthority('RECEPCIONISTA','ADMINISTRADOR')")
    @PatchMapping("/estudiantes/{idEstudiante}/contacto")
    public ResponseEntity<String> actualizarContactoEstudiante(
            @Parameter(description = "ID del estudiante") @PathVariable UUID idEstudiante,
            @Valid @RequestBody ActualizarContactoDTO dto) {

        usuarioService.actualizarContactoEstudiante(idEstudiante, dto);
        return ResponseEntity.ok("Datos de contacto actualizados exitosamente");
    }

}