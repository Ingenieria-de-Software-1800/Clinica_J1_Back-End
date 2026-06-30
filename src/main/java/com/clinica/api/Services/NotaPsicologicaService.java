package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.CompartirNotaDTO;
import com.clinica.api.DTO.NotaPsicologicaDTO;
import com.clinica.api.Models.NotaPsicologicaModel;

public interface NotaPsicologicaService {

    List<NotaPsicologicaModel> consultarNotasSeguras(UUID idExpediente, String correoOperador);


    void compartirNotaManualmente(CompartirNotaDTO dto);

    void registrarNota(NotaPsicologicaDTO dto, String correoOperador);
}