package com.clinica.api.Services.ModuloMedicos;

import java.util.List;

import com.clinica.api.DTO.ModuloMedicos.MedicoAuthDTO;
import com.clinica.api.DTO.ModuloMedicos.ObtenerMedicoDTO;
import com.clinica.api.Models.Enums.TurnoEnum;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;

public interface MedicoService {
    List<ObtenerMedicoDTO> obtenerTodosLosMedicos();

    // Añade esto a la interfaz
    MedicoAuthDTO obtenerPerfilMedicoAutenticado(String correo);

    void registrarMedicoAsociado(EmpleadoModel empleado, java.util.UUID idEspecialidad, TurnoEnum turno);
}
