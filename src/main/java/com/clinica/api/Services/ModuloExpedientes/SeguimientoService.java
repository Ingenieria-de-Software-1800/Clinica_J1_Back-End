package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.AgendarSeguimientoRequestDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoAgendadoResponseDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoResponseDTO;

public interface SeguimientoService {

    List<SeguimientoResponseDTO> obtenerSeguimientosPendientes();

    UUID agendarCitaDeSeguimiento(AgendarSeguimientoRequestDTO dto);

    List<SeguimientoAgendadoResponseDTO> obtenerSeguimientosAgendados(String correoMedico);
}
