package com.clinica.api.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.EtsModel;
import com.clinica.api.Services.EtsService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/ets")
@RequiredArgsConstructor

public class EtsController {

    private final EtsService etsService;

    @GetMapping
    public ResponseEntity<List<EtsModel>> listarCentros() {
        return ResponseEntity.ok(etsService.obtenerTodasLasEts());
    }
}
