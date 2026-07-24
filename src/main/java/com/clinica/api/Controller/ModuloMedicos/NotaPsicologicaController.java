package com.clinica.api.Controller.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaResponseDTO;
import com.clinica.api.DTO.ModuloMedicos.CompartirNotaDTO;
import com.clinica.api.Services.ModuloMedicos.NotaPsicologicaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/psicologia")
@RequiredArgsConstructor
public class NotaPsicologicaController {

    private final NotaPsicologicaService psicologiaService;

    /**
     * Consultar notas de un expediente.
     * Restringido: Solo Médico o Psicólogo pueden llamar este endpoint.
     * El servicio interno filtra si el médico tiene acceso a las notas.
     */
    @PreAuthorize("hasAnyAuthority('PSICOLOGO', 'DOCTORES', 'MEDICO')")
    @GetMapping("/expediente/{idExpediente}")
    public ResponseEntity<List<NotaPsicologicaResponseDTO>> obtenerNotas( // CAMBIO AQUÍ
            @PathVariable UUID idExpediente,
            Authentication authentication) {
        
        // Obtenemos el correo del token JWT para identificar al profesional
        String correoOperador = authentication.getName();
        
        // CAMBIO AQUÍ: La variable ahora recibe el DTO
        List<NotaPsicologicaResponseDTO> notas = psicologiaService.consultarNotasSeguras(idExpediente, correoOperador);
        
        return ResponseEntity.ok(notas);
    }

    /**
     * Permite a un psicólogo compartir una nota específica con otro profesional.
     * Restringido: Solo el rol PSICOLOGO tiene permiso para autorizar el acceso a terceros.
     */
    @PreAuthorize("hasAuthority('MEDICO', 'DOCTORES')")
    @PostMapping("/compartir")
    public ResponseEntity<String> compartirNota(@Valid @RequestBody CompartirNotaDTO dto) {
        psicologiaService.compartirNotaManualmente(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Nota compartida exitosamente");
    }

    /**
     * Endpoint opcional para registrar una nueva nota (si fuera necesario para).
     */
    @PreAuthorize("hasAnyAuthority('MEDICO','DOCTORES')")
    @PostMapping("/notas")
    public ResponseEntity<String> crearNota(@Valid @RequestBody NotaPsicologicaDTO dto, Authentication authentication) {
        // Extraemos el correo del psicólogo de su token de sesión
        String correoOperador = authentication.getName();
        psicologiaService.registrarNota(dto, correoOperador); 
        return ResponseEntity.status(HttpStatus.CREATED).body("Nota registrada correctamente");
    }
}
