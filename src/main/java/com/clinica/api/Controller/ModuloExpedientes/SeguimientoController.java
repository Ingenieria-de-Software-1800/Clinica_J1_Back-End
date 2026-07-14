package com.clinica.api.Controller.ModuloExpedientes;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.AgendarSeguimientoRequestDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoResponseDTO;
import com.clinica.api.Services.ModuloExpedientes.SeguimientoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/seguimientos")
@RequiredArgsConstructor
public class SeguimientoController {

    private final SeguimientoService seguimientoService;

    //PERMISOS DE AUTORIZACION
    //ENDPOINT PARA OBTENER LA BANDEJA DE SEGUIMIENTOS PENDIENTES
    @PreAuthorize("hasAnyAhutority('RECEPCIONISTA','MEDICO', 'ADMINISTRADOR')")
    @GetMapping("/pendientes")
    public ResponseEntity<List<SeguimientoResponseDTO>> obtenerSeguimientosPendientes(){
        return ResponseEntity.ok(seguimientoService.obtenerSeguimientosPendientes());
    }

    @PreAuthorize("hasAnyAuthority('RECEPCIONISTA', 'ADMINISTRADOR')")
    @PostMapping("/agendar")
    public ResponseEntity<Map<String, Object>> agendarSeguimiento(@Valid @RequestBody AgendarSeguimientoRequestDTO dto) {
        
        // El controlador orquesta la llamada al servicio
        UUID idNuevaCita = seguimientoService.agendarCitaDeSeguimiento(dto);
        
        // El controlador maneja el formato y los mensajes de presentación
        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "mensaje", "Cita de seguimiento agendada correctamente con éxito.",
                "idCita", idNuevaCita
            )
        );
    }

}
