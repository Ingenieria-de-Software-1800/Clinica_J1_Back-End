package com.clinica.api.Services.ModuloBusquedaSemantica;

import java.util.List;

import com.clinica.api.DTO.ModuloBusquedaSemantica.BusquedaSemanticaExpedienteDTO;

public interface BusquedaSemanticaService {
    List<BusquedaSemanticaExpedienteDTO> realizarBusqueda(String textoBusqueda);

}
