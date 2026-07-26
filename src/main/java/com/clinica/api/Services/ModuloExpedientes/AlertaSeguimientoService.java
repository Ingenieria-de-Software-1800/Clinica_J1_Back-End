package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.AlertaSeguimientoResponseDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoAtencionResponseDTO;

public interface AlertaSeguimientoService {

    List<AlertaSeguimientoResponseDTO> obtenerAlertasActivas(String correoMedico);

    void marcarAlertaComoAtendida(UUID idConsultaOrigen, String correoMedico,String observacion);

    List<SeguimientoAtencionResponseDTO> obtenerHistorialAtenciones(String correoMedico);

}
