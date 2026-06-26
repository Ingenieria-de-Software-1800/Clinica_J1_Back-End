package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.AgendaDiariaDTO;
import com.clinica.api.DTO.CancelarCitaDTO;
import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.Models.CitaModel;

public interface CitaService {

    CitaModel agendarCita(CitaDTO dto);

    //List<AgendaDTO> obtenerAgenda();
    List<AgendaDiariaDTO> obtenerAgendaDiaria(UUID idMedico, java.time.LocalDate fecha);
    CitaModel cancelarCita(UUID idCita, CancelarCitaDTO dto);
    List<CitaModel> obtenerCitasPorExpediente(UUID idExpediente);

}
