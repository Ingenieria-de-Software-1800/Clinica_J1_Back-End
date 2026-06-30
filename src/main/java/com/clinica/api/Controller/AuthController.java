package com.clinica.api.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.AuthResponseDTO;
import com.clinica.api.DTO.LoginDTO;
import com.clinica.api.Services.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginDTO dto) {
        // Delega la validación de credenciales a la capa pura de negocio
        AuthResponseDTO response = authService.autenticar(dto);
        return ResponseEntity.ok(response);
    }
}

///Logica cambiada