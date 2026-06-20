package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ConsultaDTO;
import com.clinica.api.DTO.ConsultaDTO2;
import com.clinica.api.DTO.HistorialDTO;

public interface  ConsultaService {

    ConsultaDTO2 registrarConsulta(ConsultaDTO dto);

    //Historial Clinico

    List<HistorialDTO> obtenerHistorial(UUID idEstudiante);
}
