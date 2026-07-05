package com.clinica.api.Controller.ModuloMedicos;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.ObtenerMedicoDTO;
import com.clinica.api.Services.ModuloMedicos.MedicoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final MedicoService medicoService;

    @GetMapping
    public ResponseEntity<List<ObtenerMedicoDTO>> obtenerMedicos() {
        // Devuelve HTTP 200 OK con la lista de médicos. 
        // Si no hay médicos registrados, devolverá un JSON de lista vacía [].
        List<ObtenerMedicoDTO> medicos = medicoService.obtenerTodosLosMedicos();
        return ResponseEntity.ok(medicos);
    }

    @GetMapping("/me")
    public ResponseEntity<?> obtenerMiPerfilMedico(java.security.Principal principal) {
        try {
            // principal.getName() contiene el "subject" del JWT, que en tu sistema es el correoInstitucional
            String correoUsuario = principal.getName(); 
            
            com.clinica.api.DTO.ModuloMedicos.MedicoAuthDTO miPerfil = medicoService.obtenerPerfilMedicoAutenticado(correoUsuario);
            return ResponseEntity.ok(miPerfil);
            
        } catch (jakarta.persistence.EntityNotFoundException e) {
            // Si el usuario es, por ejemplo, un estudiante o recepcionista y entra aquí, le dará 404
            return new ResponseEntity<>(e.getMessage(), org.springframework.http.HttpStatus.NOT_FOUND);
        }
    }
}