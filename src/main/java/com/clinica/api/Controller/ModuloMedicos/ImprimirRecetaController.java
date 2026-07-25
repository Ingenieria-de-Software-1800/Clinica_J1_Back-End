package com.clinica.api.Controller.ModuloMedicos;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.Services.ModuloMedicos.RecetaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recetas")
@RequiredArgsConstructor
public class ImprimirRecetaController {

    private final RecetaService recetaService;


    @GetMapping("/{idConsulta}/documento-impresion")
    public ResponseEntity<ImprimirRecetaDTO> obtenerDocumentoImpresion(@PathVariable UUID idConsulta) {
        ImprimirRecetaDTO documento = recetaService.imprimirRecetaPorConsulta(idConsulta);
        return ResponseEntity.ok(documento);
    }
}