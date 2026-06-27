package com.clinica.api.Services;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.EstudianteInformacionModel;
import com.clinica.api.Models.EstudiantesModel;

public interface EstudianteInformacionService {

    

    EstudianteInformacionModel actualizarMetricas(EstudiantesModel estudiante, AtencionMedicaDTO dto);

}
