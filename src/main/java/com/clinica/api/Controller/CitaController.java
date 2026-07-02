package com.clinica.api.Controller;


import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.AgendaDiariaDTO;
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
            
            //Devolver un Map en lugar de la entidad cruda para evitar errores de serialización con Hibernate proxies
            return new ResponseEntity<>(
                java.util.Map.of(
                    "mensaje", "Cita agendada con éxito",
                    "id", citaAgendada.getIdcita()
                ),
                HttpStatus.CREATED
            );
            
        } catch (IllegalStateException e) {
            // Error 409 Conflict: El horario ya está ocupado
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
            
        } catch (IllegalArgumentException e) {
            // Error 400 Bad Request: Faltan requisitos como el expediente o IDs no válidos
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/medico/{idMedico}/agenda")
    public ResponseEntity<?> obtenerAgendaDelMedico(
            @PathVariable UUID idMedico,
            @RequestParam(required = false) java.time.LocalDate fecha) {
        
        try {
            // Si el cliente no especifica fecha, se asigna la fecha actual (Criterio 1)
            java.time.LocalDate fechaConsulta = (fecha != null) ? fecha : java.time.LocalDate.now();
            
            List<AgendaDiariaDTO> agenda = citaService.obtenerAgendaDiaria(idMedico, fechaConsulta);
            
            // Si la agenda está vacía, se devuelve HTTP 200 OK con lista vacía.
            // El Front-End será el responsable de leer la lista vacía y mostrar el mensaje "No hay citas programadas para hoy" (Criterio 2)
            return ResponseEntity.ok(agenda);
            
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


    @PatchMapping("/{idCita}/cancelar")
    public ResponseEntity<?> cancelarCita(
            @PathVariable java.util.UUID idCita,
            @jakarta.validation.Valid @RequestBody com.clinica.api.DTO.CancelarCitaDTO dto) {
        try {
            CitaModel citaCancelada = citaService.cancelarCita(idCita, dto);
            return ResponseEntity.ok(citaCancelada);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), org.springframework.http.HttpStatus.BAD_REQUEST);
        } catch (IllegalStateException e) {
            return new ResponseEntity<>(e.getMessage(), org.springframework.http.HttpStatus.CONFLICT);
        }
    }


    @GetMapping("/estudiante/{idExpediente}")
    public ResponseEntity<List<CitaModel>> obtenerCitasDeExpediente(@PathVariable UUID idExpediente) {
        List<CitaModel> citas = citaService.obtenerCitasPorExpediente(idExpediente);
        
        // Si no hay citas, devolvemos un 204 No Content en lugar de un error 404 o una lista vacía con 200 (opcional, pero buena práctica)
        if (citas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        
        return ResponseEntity.ok(citas);
    }

}
