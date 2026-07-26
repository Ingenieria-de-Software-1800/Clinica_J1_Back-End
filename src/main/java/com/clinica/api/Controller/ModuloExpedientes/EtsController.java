package com.clinica.api.Controller.ModuloExpedientes;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.ModuloExpedientes.EtsModel;
import com.clinica.api.Services.ModuloExpedientes.EtsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ets")
@RequiredArgsConstructor
@Tag(name = "Modulo Expedientes", description = "Catálogo de Enfermedades de Transmisión Sexual (ETS) para el registro clínico del estudiante.")
public class EtsController {

    private final EtsService etsService;

    @Operation(
        summary = "Listar catálogo de ETS",
        description = "Retorna el catálogo completo de ETS utilizado en la sección de información clínica del expediente del estudiante.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Catálogo obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<EtsModel>> listarCentros() {
        return ResponseEntity.ok(etsService.obtenerTodasLasEts());
    }
}