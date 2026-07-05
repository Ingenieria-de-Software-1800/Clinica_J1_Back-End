package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.HistorialConsultaDTO;
import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;

public interface  ConsultaService {

    ConsultaModel registrarAtencionMedica(AtencionMedicaDTO dto);

    List<HistorialConsultaDTO> obtenerHistorialClinico(UUID idExpediente);
    //Historial Clinico

    ImprimirRecetaDTO imprimirReceta(UUID idConsulta);

    //List<HistorialDTO> obtenerHistorial(UUID idEstudiante);
}

