package com.clinica.api.Controller.ModuloLogin;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloLogin.AuthResponseDTO;
import com.clinica.api.DTO.ModuloLogin.LoginDTO;
import com.clinica.api.Services.ModuloLogin.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Modulo Autenticación", description = "Login del sistema y emisión de tokens JWT. Endpoints públicos, no requieren token.")
public class AuthController {

    private final AuthService authService;

    @Operation(
        summary = "Iniciar sesión",
        description = "Autentica a un usuario con su correo institucional y contraseña, y devuelve un token JWT (válido por 24 horas) junto con su rol.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa",
                        content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas", content = @Content),
            @ApiResponse(responseCode = "403", description = "Cuenta desactivada (soft delete, HU-36)", content = @Content)
        }
    )
@PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dto) {
        try {
            // Delega la validación de credenciales a la capa pura de negocio
            AuthResponseDTO response = authService.autenticar(dto);
            return ResponseEntity.ok(response);
            
        } catch (DisabledException e) {
            // CRITERIO 3 (HU-36): Bloqueo por cuenta inactiva (Soft Delete)
            // Cuando isEnabled() del usuario es false, Spring Security lanza DisabledException.
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Su cuenta ha sido desactivada. Por favor, contacte al administrador.");
                    
        } catch (BadCredentialsException e) {
            // Manejo  para contraseñas incorrectas
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Credenciales inválidas.");
        }
    }
}

///Logica cambiada