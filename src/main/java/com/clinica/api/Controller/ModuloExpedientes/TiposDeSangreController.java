package com.clinica.api.Controller.ModuloExpedientes;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.TipoSangreDTO;
import com.clinica.api.Services.ModuloExpedientes.TipoDeSangreService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tiposdesangre")
@RequiredArgsConstructor
@Tag(name = "Modulo Expedientes", description = "Catálogo de tipos de sangre para el registro clínico del estudiante.")
public class TiposDeSangreController {
    private final TipoDeSangreService tiposDeSangreService;

    @Operation(
        summary = "Listar tipos de sangre",
        description = "Retorna el catálogo completo de tipos de sangre disponibles para asignar a un expediente.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Catálogo obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<TipoSangreDTO>> listarTiposDeSangre() {
        List<TipoSangreDTO> listaSegura = tiposDeSangreService.obtenerTodosLosTipos();
        return ResponseEntity.ok(listaSegura);
    }
}