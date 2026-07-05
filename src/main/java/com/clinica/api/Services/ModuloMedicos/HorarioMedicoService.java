package com.clinica.api.Services.ModuloMedicos;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;

public interface HorarioMedicoService {
    //Configuracion de Cuadricula para Medicos con bloques de Horario
    void configurarCuadricula(UUID idMedico, List<HorarioBloqueDTO> bloques);
    // Este método lo usará recepción para saber a qué hora puede agendar
    List<HorarioBloqueDTO> obtenerDisponibilidad(UUID idMedico, LocalDate fechaObjetivo);

    List<HorarioBloqueDTO> obtenerCuadricula(UUID idMedico);
}