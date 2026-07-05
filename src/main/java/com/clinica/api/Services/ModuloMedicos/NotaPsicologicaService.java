package com.clinica.api.Services.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaDTO;
import com.clinica.api.DTO.ModuloMedicos.CompartirNotaDTO;
import com.clinica.api.Models.ModuloMedicos.NotaPsicologicaModel;

public interface NotaPsicologicaService {

    List<NotaPsicologicaModel> consultarNotasSeguras(UUID idExpediente, String correoOperador);


    void compartirNotaManualmente(CompartirNotaDTO dto);

    void registrarNota(NotaPsicologicaDTO dto, String correoOperador);
}