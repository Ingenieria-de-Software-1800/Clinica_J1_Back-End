package com.clinica.api.Controller.ModuloMedicos;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.Services.ModuloMedicos.RecetaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recetas")
@RequiredArgsConstructor
@Tag(name = "Modulo Recetas", description = "Generación del documento de receta médica lista para impresión (HU-22).")
public class ImprimirRecetaController {

    private final RecetaService recetaService;

    @Operation(
        summary = "Obtener documento de receta para impresión",
        description = "Devuelve los datos de la receta médica asociada a una consulta, listos para renderizar/imprimir con firma y sello (HU-22). "
                + "Nota: este endpoint no declara actualmente una restricción de rol explícita (@PreAuthorize); queda protegido únicamente por requerir un token JWT válido.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Documento de receta obtenido correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Consulta sin receta registrada", content = @Content)
    })
    @GetMapping("/{idConsulta}/documento-impresion")
    public ResponseEntity<ImprimirRecetaDTO> obtenerDocumentoImpresion(
            @Parameter(description = "ID de la consulta") @PathVariable UUID idConsulta) {
        ImprimirRecetaDTO documento = recetaService.imprimirRecetaPorConsulta(idConsulta);
        return ResponseEntity.ok(documento);
    }
}