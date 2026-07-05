package com.clinica.api.Services.ModuloExpedientes;

import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.Models.ModuloExpedientes.EstudianteInformacionModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;

public interface EstudianteInformacionService {

    

    EstudianteInformacionModel actualizarMetricas(EstudiantesModel estudiante, AtencionMedicaDTO dto);

}
