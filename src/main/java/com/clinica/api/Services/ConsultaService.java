package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.DTO.HistorialConsultaDTO;
import com.clinica.api.DTO.ImprimirRecetaDTO;
import com.clinica.api.Models.ConsultaModel;

public interface  ConsultaService {

    ConsultaModel registrarAtencionMedica(AtencionMedicaDTO dto);

    List<HistorialConsultaDTO> obtenerHistorialClinico(UUID idExpediente);
    //Historial Clinico

    ImprimirRecetaDTO imprimirReceta(UUID idConsulta);

    //List<HistorialDTO> obtenerHistorial(UUID idEstudiante);
}

