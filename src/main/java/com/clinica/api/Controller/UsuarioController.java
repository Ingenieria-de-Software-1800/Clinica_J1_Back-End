package com.clinica.api.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.RegistroCompletoDTO;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Services.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/registro")
    public ResponseEntity<UsuarioModel> registrarUsuarioCompleto(@Valid @RequestBody RegistroCompletoDTO dto) {
        
        // El controlador delega toda la responsabilidad transaccional y de negocio al Service
        UsuarioModel nuevoUsuario = usuarioService.RegistrarPerfilCompleto(dto);
        
        // Retorna un código HTTP 201 (Created) estándar en APIs REST
        return new ResponseEntity<>(nuevoUsuario, HttpStatus.CREATED);
    }
}
