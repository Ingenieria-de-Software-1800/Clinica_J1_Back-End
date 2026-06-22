package com.clinica.api.Controller;


import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.CancelarCitaDTO;
import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.DTO.ReprogramarCitaDTO;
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

    @PatchMapping("/cancelar/{idCita}")
    public ResponseEntity<?> cancelarCita(@PathVariable UUID idCita, 
        @Valid @RequestBody CancelarCitaDTO dto) {
        try {
            CitaModel citaCancelada = citaService.cancelarCita(idCita, dto);
            return new ResponseEntity<>(citaCancelada, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            // Error 400 Bad Request: ID de cita no válido o motivo de cancelación faltante
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /**
    @RequestMapping(value = "/reprogramar/{idCita}", method = RequestMethod.PUT)
    public ResponseEntity<?> reprogramarCita(@PathVariable UUID idCita, 
        @Valid @RequestBody ReprogramarCitaDTO dto) {
        try {
            CitaModel citaReprogramada = citaService.reprogramarCita(idCita, dto);
            return new ResponseEntity<>(citaReprogramada, HttpStatus.OK);
            
        } catch (IllegalStateException e) {
            // Error 409 Conflict: El nuevo horario ya está ocupado
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
            
        } catch (IllegalArgumentException e) {
            // Error 400 Bad Request: ID de cita no válido o datos de reprogramación faltantes/incorrectos
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
    **/
}


