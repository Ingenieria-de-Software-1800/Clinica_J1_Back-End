package com.clinica.api.Services;

import java.util.List;

import com.clinica.api.DTO.AgendaDTO;
import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.Models.CitaModel;

public interface CitaService {

    CitaModel agendarCita(CitaDTO dto);

    List<AgendaDTO> obtenerAgenda();

}
