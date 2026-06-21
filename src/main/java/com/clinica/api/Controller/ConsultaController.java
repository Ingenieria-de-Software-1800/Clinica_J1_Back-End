package com.clinica.api.Controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ConsultaDTO;
import com.clinica.api.DTO.ConsultaDTO2;
import com.clinica.api.DTO.HistorialDTO;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Services.ConsultaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/consultas")
@RequiredArgsConstructor

public class ConsultaController {

    private final ConsultaService consultaService;

    @PostMapping("/registrar")
    public ResponseEntity<?> registrarNuevaConsulta(@Valid @RequestBody RegistroConsultaDTO dto) {
        try {
            ConsultaModel consultaCreada = consultaService.registrarConsulta(dto);
            return new ResponseEntity<>(consultaCreada, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{idExpediente}/historial")
    public ResponseEntity<List<HistorialDTO>> obtenerHistorial(@PathVariable UUID idExpediente) {
        List<HistorialDTO> historial = consultaService.obtenerHistorialPorExpediente(idExpediente);
        return ResponseEntity.ok(historial);
    }
    
    @GetMapping("/historial/{idEstudiante}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> obtenerHistorial(@PathVariable UUID idEstudiante) {

        List<HistorialDTO> historial = consultaService.obtenerHistorial(idEstudiante);

        if (historial.isEmpty()) {
            return ResponseEntity.ok(
                Map.of("mensaje", "El paciente no registra consultas anteriores")
            );
        }

        
        return ResponseEntity.ok(historial);
    }
    
    
}
//Nuevas IMplementacion
