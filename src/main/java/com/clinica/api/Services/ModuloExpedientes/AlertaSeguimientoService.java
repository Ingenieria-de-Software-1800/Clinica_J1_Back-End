package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.AlertaSeguimientoResponseDTO;

public interface AlertaSeguimientoService {

    List<AlertaSeguimientoResponseDTO> obtenerAlertasActivas(String correoMedico);

    void marcarAlertaComoAtendida(UUID idConsultaOrigen, String correoMedico,String observacion);


}
