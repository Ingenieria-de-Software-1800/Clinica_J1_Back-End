package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;

import com.clinica.api.DTO.ModuloExpedientes.TipoSangreDTO;

public interface TipoDeSangreService {

    List<TipoSangreDTO> obtenerTodosLosTipos();

}
