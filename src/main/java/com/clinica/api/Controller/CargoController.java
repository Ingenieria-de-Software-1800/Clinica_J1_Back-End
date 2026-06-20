package com.clinica.api.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.Models.CargoModel;
import com.clinica.api.Services.CargoService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/cargos")
@RequiredArgsConstructor

public class CargoController {

    private final  CargoService cargoService;

    @GetMapping
    public ResponseEntity<List<CargoModel>> listarCentros() {
        return ResponseEntity.ok(cargoService.obtenerTodosLosCargos());
    }

}
    