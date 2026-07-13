package com.clinica.api.Services.ModuloExpedientes;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.InformacionResponseDTO;
import com.clinica.api.Models.ModuloExpedientes.EstudianteInformacionModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.EtsModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteInformacionRepository;
import com.clinica.api.Repository.ModuloExpedientes.EtsRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstudianteInformacionServiceImpl implements EstudianteInformacionService {

    private final EstudianteInformacionRepository informacionRepository;
    private final EtsRepository etsRepository;
    private final ExpedienteRepository expedienteRepository;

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

        if (dto.getIdets() != null) {
            EtsModel ets = etsRepository.findById(dto.getIdets())
                    .orElseThrow(() -> new IllegalArgumentException("La ETS seleccionada no existe."));
            infoPaciente.setEts(ets);
        }

        return informacionRepository.save(infoPaciente);
    }

    @Override
    @Transactional
    public InformacionResponseDTO actualizarMetricasPorExpediente(UUID idExpediente, AtencionMedicaDTO dto) {

        ExpedienteModel expediente = expedienteRepository.findById(idExpediente)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el expediente indicado."));

        EstudianteInformacionModel info = actualizarMetricas(expediente.getEstudiante(), dto);

        String nombreEts = info.getEts() != null ? info.getEts().getNombre() : null;

        return new InformacionResponseDTO(
                info.getIdEstudianteInformacion(),
                info.getEstatura(),
                info.getPeso(),
                info.getDiabetes(),
                nombreEts
        );
    }
}
