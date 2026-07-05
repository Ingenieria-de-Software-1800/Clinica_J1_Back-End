package com.clinica.api.Controller.ModuloExpedientes;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.ModuloExpedientes.CentroModel;
import com.clinica.api.Services.ModuloExpedientes.CentroService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/centros")
@RequiredArgsConstructor

public class CentroController {

    private final  CentroService centroService;

    @GetMapping
    public ResponseEntity<List<CentroModel>> listarCentros() {
        return ResponseEntity.ok(centroService.obtenerTodosLosCentros());
    }
    
    

}
