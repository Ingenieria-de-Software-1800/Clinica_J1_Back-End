package com.clinica.api.Services;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.ConsultaModel;

public interface  ConsultaService {

    ConsultaModel registrarAtencionMedica(AtencionMedicaDTO dto);

    //Historial Clinico

    //List<HistorialDTO> obtenerHistorial(UUID idEstudiante);
}
