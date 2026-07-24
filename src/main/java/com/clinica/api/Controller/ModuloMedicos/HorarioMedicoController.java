package com.clinica.api.Controller.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.Services.ModuloMedicos.HorarioMedicoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/medicos/{idMedico}/horarios")
@RequiredArgsConstructor
public class HorarioMedicoController {

    private final HorarioMedicoService horarioService;

    /**
     * Criterio 1: Administrador configura cuadricula semanal
     */
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PostMapping
    public ResponseEntity<String> configurarHorarios(
            @PathVariable UUID idMedico, 
            @Valid @RequestBody List<HorarioBloqueDTO> bloques) {
        
        horarioService.configurarCuadricula(idMedico, bloques);
        return ResponseEntity.ok("Horarios configurados correctamente.");
    }


    /**
     * Endpoint GET: Devuelve la cuadrícula de horarios configurada para el médico.
     * Útil para que el frontend pinte los horarios actuales antes de editarlos.
     */
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @GetMapping
    public ResponseEntity<List<HorarioBloqueDTO>> obtenerHorarios(@PathVariable UUID idMedico) {
        List<HorarioBloqueDTO> cuadricula = horarioService.obtenerCuadricula(idMedico);
        return ResponseEntity.ok(cuadricula);
    }


    /**
     * Endpoint GET: Disponibilidad del médico para una fecha específica.
     * El frontend consulta esto al agendar una cita para mostrar las horas libres.
     * Ahora el estudiante puede ver la disponibilidad del medico.
     */
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'RECEPCIONISTA', 'ESTUDIANTE')")
    @GetMapping("/disponibilidad")
    public ResponseEntity<List<HorarioBloqueDTO>> obtenerDisponibilidad(
            @PathVariable UUID idMedico,
            @org.springframework.web.bind.annotation.RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate fecha) {

        List<HorarioBloqueDTO> disponibilidad = horarioService.obtenerDisponibilidad(idMedico, fecha);
        return ResponseEntity.ok(disponibilidad);
    }
}
