
package com.clinica.api.DTO.ModuloBusquedaSemantica;

import java.util.UUID;


public interface ExpedienteBusquedaProjection {
    UUID getIdExpediente(); // Lo recibimos como String temporalmente
    String getNombreCompleto();
    String getFragmentoRelevante();
    Double getRelevancia();
}