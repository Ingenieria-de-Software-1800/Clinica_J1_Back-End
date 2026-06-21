package com.clinica.api.Services;

import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.EstadoCitasModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.EstadoCitasRepository;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final EstudianteRepository estudianteRepository;
    private final MedicoRepository medicoRepository;
    private final EstadoCitasRepository estadoCitasRepository;

    @Override
    @Transactional
    public CitaDTO2 agendarCita(CitaDTO dto) {
    
        EstudiantesModel estudiante = estudianteRepository
                .findById(dto.getIdEstudiante())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El estudiante no tiene un expediente registrado. " +
                        "Debe crear el expediente antes de agendar una cita."));

        MedicoModel medico = medicoRepository
                .findById(dto.getIdMedico())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el profesional con ID: " + dto.getIdMedico()));
        boolean horarioOcupado = citaRepository.existsByMedico_IdmedicoAndFechaAndHorainicio(
                dto.getIdMedico(),
                dto.getFecha(),
                dto.getHorainicio());                                    
        if (horarioOcupado) {
            throw new HorarioNoDisponibleException(
                    "Horario no disponible para este medico");
        }    

        CitaModel cita = new CitaModel();
        cita.setEstudiante(estudiante); 
        cita.setMedico(medico);
        cita.setFecha(dto.getFecha());
        cita.setHorainicio(dto.getHorainicio());        
        cita.setHorafin(dto.getHorafin());
        
        cita = citaRepository.save(cita);

        return toResponseDTO(cita);
    }

    private CitaDTO2 toResponseDTO(CitaModel cita) {
        EstudiantesModel estudiante = cita.getEstudiante();
        PersonaModel persona = (estudiante != null) ? estudiante.getPersona() : null;
        
        // 1. Criterio de Aceptación 2: Validar que el estudiante tenga un expediente
        if (!expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())) {
            throw new IllegalArgumentException("El estudiante no cuenta con un expediente creado. Debe crear el expediente primero.");
        }

        // 2. Criterio de Aceptación 1: Validar cruce de horarios para el médico
        if (citaRepository.existsByMedico_IdmedicoAndFechaAndHoraInicio(dto.getIdMedico(), dto.getFecha(), dto.getHoraInicio())) {
            throw new IllegalStateException("Horario no disponible para este profesional");
        }

        return new CitaDTO2(
        cita.getIdcita(),
        estudiante != null ? estudiante.getIdestudiante() : null,
                nombrePaciente,
                estudiante != null ? estudiante.getNoCuenta() : "",
                medico != null ? medico.getIdmedico() : null,
                nombreMedico,
                cita.getFecha(),
                cita.getHorainicio(),
                cita.getHorafin(),
                cita.getEstadoCita()
                
        );
        
        
       
       
    }
}