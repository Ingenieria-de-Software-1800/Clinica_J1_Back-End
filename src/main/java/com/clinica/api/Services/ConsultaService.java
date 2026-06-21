package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.HistorialDTO;
import com.clinica.api.DTO.RegistroConsultaDTO;
import com.clinica.api.Models.ConsultaModel;

public interface  ConsultaService {

    ConsultaModel registrarConsulta(RegistroConsultaDTO dto);

    List<HistorialDTO> obtenerHistorialPorExpediente(UUID idExpediente);
}
