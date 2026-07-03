package com.clinica.api.Services;


import com.clinica.api.DTO.RecetaDTO;
import com.clinica.api.DTO.RecetaResponseDTO;
import java.util.UUID;

public interface RecetaService {
    RecetaResponseDTO crearReceta(UUID idConsulta, RecetaDTO dto,String correoMedico);

}
