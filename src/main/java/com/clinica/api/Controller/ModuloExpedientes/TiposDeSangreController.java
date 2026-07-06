package com.clinica.api.Controller.ModuloExpedientes;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.TipoSangreDTO;
import com.clinica.api.Services.ModuloExpedientes.TipoDeSangreService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tiposdesangre")
@RequiredArgsConstructor
public class TiposDeSangreController {
    private final TipoDeSangreService tiposDeSangreService;

@GetMapping
    public ResponseEntity<List<TipoSangreDTO>> listarTiposDeSangre() {
        List<TipoSangreDTO> listaSegura = tiposDeSangreService.obtenerTodosLosTipos();
        return ResponseEntity.ok(listaSegura);
    }
}