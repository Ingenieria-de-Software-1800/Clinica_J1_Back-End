package com.clinica.api.Controller.ModuloMedicos;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.ConstanciaIncapacidadDTO;
import com.clinica.api.Services.ModuloExpedientes.DocumentoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/documentos")
@RequiredArgsConstructor
public class DocumentoMedicoController {

    private final DocumentoService documentoService;

    /**
     * Endpoint para obtener los datos de la constancia de incapacidad.
     * Criterio de Aceptación: Acceso habilitado para Médico y Recepción.
     */
    @PreAuthorize("hasAnyAuthority('DOCTORES', 'MEDICO', 'RECEPCIONISTA')")
    @GetMapping("/incapacidad/{idConsulta}")
    public ResponseEntity<ConstanciaIncapacidadDTO> obtenerConstanciaIncapacidad(@PathVariable UUID idConsulta) {
        ConstanciaIncapacidadDTO constancia = documentoService.generarConstanciaIncapacidadDTO(idConsulta);
        return ResponseEntity.ok(constancia);
    }
}
