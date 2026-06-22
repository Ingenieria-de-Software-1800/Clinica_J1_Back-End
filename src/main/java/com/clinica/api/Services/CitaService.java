package com.clinica.api.Services;

import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.Models.CitaModel;
import java.util.UUID;
import com.clinica.api.DTO.CancelarCitaDTO;
import com.clinica.api.DTO.ReprogramarCitaDTO;
// import com.clinica.api.DTO.AgendaDTO;


public interface CitaService {

    CitaModel agendarCita(CitaDTO dto);

    // List<AgendaDTO> obtenerAgenda();

    CitaModel cancelarCita(UUID idCita, CancelarCitaDTO dto);

    //CitaModel reprogramarCita(UUID idCita, ReprogramarCitaDTO dto);
}

