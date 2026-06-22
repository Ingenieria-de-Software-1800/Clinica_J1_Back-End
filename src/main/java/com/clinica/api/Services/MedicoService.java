package com.clinica.api.Services;

import java.util.List;

import com.clinica.api.DTO.MedicoAuthDTO;
import com.clinica.api.DTO.ObtenerMedicoDTO;
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.Enums.TurnoEnum;

public interface MedicoService {
    List<ObtenerMedicoDTO> obtenerTodosLosMedicos();

    // Añade esto a la interfaz
    MedicoAuthDTO obtenerPerfilMedicoAutenticado(String correo);

    void registrarMedicoAsociado(EmpleadoModel empleado, java.util.UUID idEspecialidad, TurnoEnum turno);
}
