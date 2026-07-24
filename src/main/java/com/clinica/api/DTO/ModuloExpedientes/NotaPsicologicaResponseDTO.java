package com.clinica.api.DTO.ModuloExpedientes;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotaPsicologicaResponseDTO {
    private UUID idNota;
    private LocalDateTime fecha;
    private String contenido;
    private String nombrePsicologo;
}