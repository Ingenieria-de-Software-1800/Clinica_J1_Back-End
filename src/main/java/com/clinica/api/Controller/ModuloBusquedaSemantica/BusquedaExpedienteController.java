package com.clinica.api.Controller.ModuloBusquedaSemantica;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloBusquedaSemantica.BusquedaSemanticaExpedienteDTO;
import com.clinica.api.Services.ModuloBusquedaSemantica.BusquedaSemanticaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/expedientes")
@RequiredArgsConstructor
@Tag(name = "Modulo Expedientes", description = "Gestión y búsqueda avanzada de expedientes médicos.")
public class BusquedaExpedienteController {

    private final BusquedaSemanticaService busquedaService;

    @Operation(
        summary = "Búsqueda semántica de texto libre (FTS)",
        description = "Permite buscar pacientes mediante síntomas o diagnósticos. Ordena por relevancia semántica.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @PreAuthorize("hasAnyAuthority('RECEPCIONISTA', 'MEDICO', 'ADMINISTRADOR')")
    @GetMapping("/buscar/semantica")
    public ResponseEntity<List<BusquedaSemanticaExpedienteDTO>> buscarPorTextoLibre( // Cambiamos a DTO aquí
            @Parameter(description = "Texto a buscar (ej: asma, fiebre)", required = true)
            @RequestParam("q") String query) {
            
        return ResponseEntity.ok(busquedaService.realizarBusqueda(query));
    }
}
