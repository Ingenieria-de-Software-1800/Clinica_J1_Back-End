package com.clinica.api.Controller.ModuloUsuarios;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.ModuloUsuarios.CargoModel;
import com.clinica.api.Services.ModuloUsuarios.CargoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/cargos")
@RequiredArgsConstructor
@Tag(name = "Modulo Usuarios", description = "Gestión de usuarios, cargos, especialidades y roles del personal (HU-34).")
public class CargoController {

    private final  CargoService cargoService;

    @Operation(
        summary = "Listar cargos",
        description = "Retorna el catálogo de cargos del personal, usado para poblar el formulario de creación de empleados.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "200", description = "Catálogo de cargos obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<CargoModel>> listarCentros() {
        return ResponseEntity.ok(cargoService.obtenerTodosLosCargos());
    }

}