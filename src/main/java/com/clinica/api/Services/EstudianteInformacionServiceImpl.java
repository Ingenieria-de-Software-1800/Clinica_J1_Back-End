package com.clinica.api.Services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.EstudianteInformacionModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Repository.EstudianteInformacionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstudianteInformacionServiceImpl implements EstudianteInformacionService {

    private final EstudianteInformacionRepository informacionRepository;

    @Override
    @Transactional
    public EstudianteInformacionModel actualizarMetricas(EstudiantesModel estudiante, AtencionMedicaDTO dto) {
        
        // Buscamos si ya tiene registro. Si no, instanciamos uno nuevo.
        EstudianteInformacionModel infoPaciente = informacionRepository
                .findByEstudiante_Idestudiante(estudiante.getIdestudiante())
                .orElse(new EstudianteInformacionModel());

        infoPaciente.setEstudiante(estudiante);
        infoPaciente.setEstatura(dto.getEstatura());
        infoPaciente.setPeso(dto.getPeso());
        infoPaciente.setDiabetes(dto.getDiabetes());
        // El campo idEts queda intacto o null hasta que se desarrolle esa parte
        
        // Guardamos la información en su tabla
        return informacionRepository.save(infoPaciente);
    }
}
