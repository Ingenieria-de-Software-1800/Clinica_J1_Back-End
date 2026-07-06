package com.clinica.api.Services.ModuloCitas;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaResponseDTO;
import com.clinica.api.DTO.ModuloMedicos.AgendaDiariaDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;

public interface CitaService {

    CitaModel agendarCita(CitaDTO dto);

    //List<AgendaDTO> obtenerAgenda();
    List<AgendaDiariaDTO> obtenerAgendaDiaria(UUID idMedico, java.time.LocalDate fecha);
    CitaModel cancelarCita(UUID idCita, CancelarCitaDTO dto);
    //List<CitaModel> obtenerCitasPorExpediente(UUID idExpediente);

    List<CitaResponseDTO> obtenerCitasPorExpediente(UUID idExpediente);

}
