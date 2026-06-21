package com.clinica.api.Controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Services.CitaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @PostMapping("/agendar")
    public ResponseEntity<?> agendarCita(@Valid @RequestBody CitaDTO dto) {
        try {
            CitaModel citaAgendada = citaService.agendarCita(dto);
            return new ResponseEntity<>(citaAgendada, HttpStatus.CREATED);
            
        } catch (IllegalStateException e) {
            // Error 409 Conflict: El horario ya está ocupado
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
            
        } catch (IllegalArgumentException e) {
            // Error 400 Bad Request: Faltan requisitos como el expediente o IDs no válidos
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}


