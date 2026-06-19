package com.clinica.api.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import com.clinica.api.DTO.ConsultaDTO;
import com.clinica.api.DTO.ConsultaDTO2;

import com.clinica.api.Services.ConsultaService;

import jakarta.validation.Valid;


import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/consultas")
@RequiredArgsConstructor

public class ConsultaController {

    private final ConsultaService consultaService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ConsultaDTO2> registrarConsulta(
            @Valid @RequestBody ConsultaDTO dto) {

        ConsultaDTO2 response = consultaService.registrarConsulta(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
