package com.clinica.api.Services.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaResponseDTO;
import com.clinica.api.DTO.ModuloMedicos.CompartirNotaDTO;

public interface NotaPsicologicaService {

    List<NotaPsicologicaResponseDTO> consultarNotasSeguras(UUID idExpediente, String correoOperador);


    void compartirNotaManualmente(CompartirNotaDTO dto);

    void registrarNota(NotaPsicologicaDTO dto, String correoOperador);
}