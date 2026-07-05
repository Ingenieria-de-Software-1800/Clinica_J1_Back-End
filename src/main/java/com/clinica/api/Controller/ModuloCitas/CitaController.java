package com.clinica.api.Controller.ModuloCitas;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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

import com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaResponseDTO;
import com.clinica.api.DTO.ModuloMedicos.AgendaDiariaDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Services.ModuloCitas.CitaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @PostMapping("/agendar")
    public ResponseEntity<Map<String, Object>> agendarCita(@Valid @RequestBody CitaDTO dto) {

        CitaModel citaAgendada = citaService.agendarCita(dto);
        
        // Retorno seguro y exacto para el Front-End
        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "mensaje", "Cita agendada con éxito",
                "id", citaAgendada.getIdcita()
            )
        );
    }

    @GetMapping("/medico/{idMedico}/agenda")
    public ResponseEntity<List<AgendaDiariaDTO>> obtenerAgendaDelMedico(
            @PathVariable UUID idMedico,
            @RequestParam(required = false) LocalDate fecha) {
        
        LocalDate fechaConsulta = (fecha != null) ? fecha : LocalDate.now();
        List<AgendaDiariaDTO> agenda = citaService.obtenerAgendaDiaria(idMedico, fechaConsulta);
        
        return ResponseEntity.ok(agenda);
    }

    @PatchMapping("/{idCita}/cancelar")
    public ResponseEntity<Map<String, Object>> cancelarCita(
            @PathVariable UUID idCita, 
            @Valid @RequestBody CancelarCitaDTO dto) { 
            
        CitaModel citaCancelada = citaService.cancelarCita(idCita, dto);
        
        // Incluimos la llave "estado" extrayéndola de manera segura
        return ResponseEntity.ok(
            Map.of(
                "mensaje", "Cita cancelada con éxito",
                "id", citaCancelada.getIdcita(),
                "estado", citaCancelada.getEstadoCita() != null ? citaCancelada.getEstadoCita().getEstado() : "Cancelada"
            )
        );
    }

    @GetMapping("/estudiante/{idExpediente}")
    public ResponseEntity<List<CitaResponseDTO>> obtenerCitasDeExpediente(@PathVariable UUID idExpediente) {
        List<CitaModel> citas = citaService.obtenerCitasPorExpediente(idExpediente);
        
        if (citas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        
        // Aplicando el DTO para mantener la arquitectura limpia (Reemplaza al HashMap)
        List<CitaResponseDTO> respuesta = citas.stream()
            .map(cita -> {
                CitaResponseDTO dto = new CitaResponseDTO();
                dto.setIdCita(cita.getIdcita());
                dto.setFecha(cita.getFecha());
                dto.setHoraInicio(cita.getHorainicio());
                dto.setEstado(cita.getEstadoCita() != null ? cita.getEstadoCita().getEstado() : "Pendiente");
                return dto;
            })
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(respuesta);
    }
}