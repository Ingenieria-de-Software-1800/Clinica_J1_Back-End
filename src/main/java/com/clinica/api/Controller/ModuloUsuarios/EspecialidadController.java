package com.clinica.api.Controller.ModuloUsuarios;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloUsuarios.EspecialidadDTO;
import com.clinica.api.Services.ModuloUsuarios.EspecialidadService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/especialidades")
@RequiredArgsConstructor
public class EspecialidadController {

    private final EspecialidadService especialidadService;

    @GetMapping
    public ResponseEntity<List<EspecialidadDTO>> listarEspecialidades() {
        return ResponseEntity.ok(especialidadService.obtenerTodas());
    }
}