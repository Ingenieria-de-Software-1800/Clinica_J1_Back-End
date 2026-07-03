package com.clinica.api.Controller;

import com.clinica.api.DTO.RecetaDTO;
import com.clinica.api.DTO.RecetaResponseDTO;
import com.clinica.api.Services.RecetaService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;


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