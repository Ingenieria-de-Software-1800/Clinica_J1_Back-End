package com.clinica.api.DTO.ModuloBusquedaSemantica;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BusquedaSemanticaExpedienteDTO {


    private UUID idExpediente;
    private String nombreCompleto;
    private String fragmentoRelevante;
    private Double relevancia;
}
