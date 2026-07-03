package com.clinica.api.Controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ImprimirRecetaDTO;
import com.clinica.api.Services.ConsultaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recetas")
@RequiredArgsConstructor
public class ImprimirRecetaController {

    private final ConsultaService consultaService;


    @GetMapping("/{id}/documento-impresion")
    public ResponseEntity<ImprimirRecetaDTO> obtenerDocumentoImpresion(@PathVariable UUID id) {
        ImprimirRecetaDTO documento = consultaService.imprimirReceta(id);
        return ResponseEntity.ok(documento);
    }
}