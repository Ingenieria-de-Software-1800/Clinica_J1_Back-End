package com.clinica.api.Controller.ModuloCitas;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.HistorialConsultaDTO;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Services.ModuloExpedientes.ConsultaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/consultas")
@RequiredArgsConstructor
public class ConsultaController {

    private final ConsultaService consultaService;

    @PreAuthorize("hasAnyAuthority('DOCTORES', 'MEDICO')")
    @PostMapping("/atencion")
    public ResponseEntity<java.util.Map<String, Object>> registrarAtencionMedica(@Valid @RequestBody AtencionMedicaDTO dto) {
        
        ConsultaModel consultaGuardada = consultaService.registrarAtencionMedica(dto);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(
            java.util.Map.of(
                "mensaje", "Consulta guardada exitosamente",
                "idConsulta", consultaGuardada.getIdConsultas() 
            )
        );
    }

    @GetMapping("/{idExpediente}/historial")
    public ResponseEntity<?> obtenerHistorialPaciente(@PathVariable java.util.UUID idExpediente) {
        try {
            List<HistorialConsultaDTO> historial = consultaService.obtenerHistorialClinico(idExpediente);
            
            // Retorna HTTP 200 OK. 
            // Si la lista está vacía ([]), el Front-End mostrará el mensaje del Criterio 2.
            return ResponseEntity.ok(historial);
            
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), org.springframework.http.HttpStatus.BAD_REQUEST);
        }
    }

}
