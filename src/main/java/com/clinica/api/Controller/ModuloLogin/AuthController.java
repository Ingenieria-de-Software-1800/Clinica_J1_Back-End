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

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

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