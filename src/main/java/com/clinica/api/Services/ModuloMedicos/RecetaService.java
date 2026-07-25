package com.clinica.api.Services.ModuloMedicos;


import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.MedicamentoDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaResponseDTO;

public interface RecetaService {
    RecetaResponseDTO crearReceta(UUID idConsulta, RecetaDTO dto,String correoMedico);

    ImprimirRecetaDTO imprimirReceta(UUID idReceta);

    //diferencia 
    ImprimirRecetaDTO imprimirRecetaPorConsulta(UUID idConsulta);

    void generarRecetaInterna(UUID idConsulta, List<MedicamentoDTO> medicamentos);

}
