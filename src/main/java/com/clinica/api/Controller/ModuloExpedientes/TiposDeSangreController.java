package com.clinica.api.Controller.ModuloExpedientes;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.ModuloExpedientes.TiposDeSangreModel;
import com.clinica.api.Repository.ModuloExpedientes.TiposDeSangreRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tiposdesangre")
@RequiredArgsConstructor
public class TiposDeSangreController {
    private final TiposDeSangreRepository tiposDeSangreRepository;

    @GetMapping
    public ResponseEntity<List<TiposDeSangreModel>> listarTiposDeSangre() {
        return ResponseEntity.ok(tiposDeSangreRepository.findAll());
    }
}