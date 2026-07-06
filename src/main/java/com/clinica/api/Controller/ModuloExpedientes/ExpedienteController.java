package com.clinica.api.Controller.ModuloExpedientes;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Services.ModuloExpedientes.ExpedienteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/expedientes")
@RequiredArgsConstructor
public class ExpedienteController {

    // Dependencia acoplada a la abstracción (Interfaz), no a la implementación
    private final ExpedienteService expedienteService;


    @PostMapping
    public ResponseEntity<ExpedienteModel> crearExpediente(@Valid @RequestBody ExpedienteDTO dto) {
        ExpedienteModel nuevoExpediente = expedienteService.registrarExpediente(dto);
        return new ResponseEntity<>(nuevoExpediente, HttpStatus.CREATED);
    }

    @GetMapping("/buscar/{numeroCuenta}")
    public ResponseEntity<ExpedienteModel> buscarExpediente(@PathVariable String numeroCuenta) {
        ExpedienteModel expediente = expedienteService.buscarPorCuenta(numeroCuenta);
        return ResponseEntity.ok(expediente);


    }

    @GetMapping("/buscar/nombre/{termino}")
    public ResponseEntity<List<ExpedienteModel>> buscarPorNombre(@PathVariable String termino) {
        List<ExpedienteModel> expedientes = expedienteService.buscarPorNombre(termino);
        return ResponseEntity.ok(expedientes);

    }

    @PatchMapping("/{idExpediente}/tipo-sangre")
    public ResponseEntity<?> actualizarTipoSangre(
            @PathVariable java.util.UUID idExpediente,
            @Valid @RequestBody com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO dto) {
        
        try {
            expedienteService.actualizarTipoSangre(idExpediente, dto);
            
            return ResponseEntity.ok(
                java.util.Map.of(
                    "mensaje", "Tipo de sangre actualizado correctamente",
                    "idTipoSangre", dto.getIdTipoSangre()
                )
            );
            
        } catch (jakarta.persistence.EntityNotFoundException e) {
            return new ResponseEntity<>(
                java.util.Map.of("error", e.getMessage()), 
                org.springframework.http.HttpStatus.NOT_FOUND
            );
        }
    }
}