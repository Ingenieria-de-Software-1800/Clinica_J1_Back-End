package com.clinica.api.Services;

import java.util.List;

import com.clinica.api.DTO.MedicoAuthDTO;
import com.clinica.api.DTO.ObtenerMedicoDTO;

public interface MedicoService {
    List<ObtenerMedicoDTO> obtenerTodosLosMedicos();

    // Añade esto a la interfaz
    MedicoAuthDTO obtenerPerfilMedicoAutenticado(String correo);
}
