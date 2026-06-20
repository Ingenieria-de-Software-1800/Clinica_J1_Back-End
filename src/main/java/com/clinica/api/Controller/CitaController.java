package com.clinica.api.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.AgendaDTO;
import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.DTO.CitaDTO2;
import com.clinica.api.Services.CitaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor

public class CitaController {

private final CitaService citaService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CitaDTO2> agendarCita(@Valid @RequestBody CitaDTO dto) {

        CitaDTO2 response = citaService.agendarCita(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/agenda/diaria")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> obtenerAgenda() {
        List<AgendaDTO> agenda = citaService.obtenerAgenda();
        if (agenda.isEmpty()) {
            return ResponseEntity.ok(
                Map.of("message", "No hay citas agendadas para hoy.")
                );
        }

        return ResponseEntity.ok(agenda);
    }

}
