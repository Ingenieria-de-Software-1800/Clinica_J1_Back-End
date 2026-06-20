package com.clinica.api.Services;

import java.util.List;

import com.clinica.api.DTO.AgendaDTO;
import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.DTO.CitaDTO2;

public interface CitaService {

    CitaDTO2 agendarCita(CitaDTO dto);

    List<AgendaDTO> obtenerAgenda();

}
