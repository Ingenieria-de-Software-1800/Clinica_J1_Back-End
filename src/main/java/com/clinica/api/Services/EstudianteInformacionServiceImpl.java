package com.clinica.api.Services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.EstudianteInformacionModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.EtsModel;
import com.clinica.api.Repository.EstudianteInformacionRepository;
import com.clinica.api.Repository.EtsRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstudianteInformacionServiceImpl implements EstudianteInformacionService {

    private final EstudianteInformacionRepository informacionRepository;
    private final EtsRepository etsRepository;
    @Override
    @Transactional
    public EstudianteInformacionModel actualizarMetricas(EstudiantesModel estudiante, AtencionMedicaDTO dto) {
        
        EstudianteInformacionModel infoPaciente = informacionRepository
                .findByEstudiante_Idestudiante(estudiante.getIdestudiante())
                .orElse(new EstudianteInformacionModel());

        infoPaciente.setEstudiante(estudiante);
        infoPaciente.setEstatura(dto.getEstatura());
        infoPaciente.setPeso(dto.getPeso());
        infoPaciente.setDiabetes(dto.getDiabetes());
        
        // ✅ AHORA SÍ: Asignamos el objeto ETS real
        if (dto.getIdets() != null) {
            EtsModel ets = etsRepository.findById(dto.getIdets())
                .orElseThrow(() -> new IllegalArgumentException("La ETS seleccionada no existe."));
            infoPaciente.setEts(ets);
        }
        
        return informacionRepository.save(infoPaciente);
    }
    
}
