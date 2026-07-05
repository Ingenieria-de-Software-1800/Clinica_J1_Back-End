package com.clinica.api.Controller.ModuloMedicos;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloMedicos.RecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaResponseDTO;
import com.clinica.api.Services.ModuloMedicos.RecetaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/recetas/consultas")
@RequiredArgsConstructor
public class RecetaController {

    private final RecetaService recetaService;

    @PostMapping("/{idConsulta}/receta")
    public ResponseEntity<RecetaResponseDTO> crearReceta(
            @PathVariable UUID idConsulta,
            @Valid @RequestBody RecetaDTO dto,
            @RequestHeader("correoMedico") String correoMedico) {
        RecetaResponseDTO responseDTO = recetaService.crearReceta(idConsulta, dto, correoMedico);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }
}
