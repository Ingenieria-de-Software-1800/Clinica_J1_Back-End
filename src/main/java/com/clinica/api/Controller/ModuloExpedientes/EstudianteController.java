package com.clinica.api.Controller.ModuloExpedientes;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
public class EstudianteController {
    private final EstudianteRepository estudianteRepository;

    @GetMapping("/buscar/{noCuenta}")
    public ResponseEntity<EstudiantesModel> buscarPorCuenta(@PathVariable String noCuenta) {
        EstudiantesModel estudiante = estudianteRepository.findByNoCuenta(noCuenta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró estudiante con esa cuenta."));
        return ResponseEntity.ok(estudiante);
    }
}