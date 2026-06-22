package com.clinica.api.Services;


import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.CancelarCitaDTO;
import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.DTO.ReprogramarCitaDTO;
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
    public CitaModel agendarCita(CitaDTO dto) {
        
        // 1. Criterio de Aceptación 2: Validar que el estudiante tenga un expediente
        if (!expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())) {
            throw new IllegalArgumentException("El estudiante no cuenta con un expediente creado. Debe crear el expediente primero.");
        }

        // 2. Criterio de Aceptación 1: Validar cruce de horarios para el médico
        if (citaRepository.existsByMedico_IdmedicoAndFechaAndHoraInicio(dto.getIdMedico(), dto.getFecha(), dto.getHoraInicio())) {
            throw new IllegalStateException("Horario no disponible para este profesional");
        }

        // 3. Buscar entidades foráneas
        EstudiantesModel estudiante = estudianteRepository.findById(dto.getIdEstudiante())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante indicado no existe."));
        MedicoModel medico = medicoRepository.findById(dto.getIdMedico())
                .orElseThrow(() -> new IllegalArgumentException("El profesional indicado no existe."));
        EstadoCitasModel estadoCita = estadoCitasRepository.findById(dto.getIdEstadoCita())
                .orElseThrow(() -> new IllegalArgumentException("El estado de cita indicado no existe."));

        // 4. Mapear y guardar
        CitaModel nuevaCita = new CitaModel();
        nuevaCita.setEstudiante(estudiante);
        nuevaCita.setMedico(medico);
        nuevaCita.setFecha(dto.getFecha());
        nuevaCita.setHorainicio(dto.getHoraInicio());
        nuevaCita.setHorafin(dto.getHoraFin());
        nuevaCita.setEstadoCita(estadoCita);

        return citaRepository.save(nuevaCita);
    }

    @Override
    public CitaModel cancelarCita(UUID idCita, CancelarCitaDTO dto) {
        
        CitaModel cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException("La cita indicada no existe."));

                if ("Cancelada".equalsIgnoreCase(cita.getEstadoCita().getEstado())) {
                    throw new IllegalStateException("La cita ya se encuentra cancelada.");
                }
                EstadoCitasModel estadoCancelada = estadoCitasRepository.findAll().stream()
                        .filter(e -> "Cancelada".equalsIgnoreCase(e.getEstado()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("El estado 'Cancelada' no está definido en el sistema."));

                        cita.setEstadoCita(estadoCancelada);
                        cita.setMotivoCancelacion(dto.getMotivoCancelacion());
                        cita.setFechaCancelacion(LocalDateTime.now());
                        return citaRepository.save(cita);
        
    }
    @Override
        public CitaModel reprogramarCita(UUID idCita, ReprogramarCitaDTO dto) {
                CitaModel cita = citaRepository.findById(idCita)
                        .orElseThrow(() -> new IllegalArgumentException("La cita indicada no existe."));
        
                if ("Cancelada".equalsIgnoreCase(cita.getEstadoCita().getEstado())) {
                throw new IllegalStateException("No se puede reprogramar una cita cancelada.");
                }
        
                if (citaRepository.existeConflictoReprogramacionCita(
                        cita.getMedico().getIdmedico(), dto.getNuevaFecha(), dto.getNuevaHoraInicio(), idCita)) {
                        throw new IllegalStateException("El nuevo horario propuesto no está disponible para este profesional.");
                }
                MedicoModel medico = medicoRepository.findById(cita.getMedico().getIdmedico())
                        .orElseThrow(() -> new IllegalArgumentException("El profesional asociado a la cita no existe."));
        
                 EstadoCitasModel estadoReprogramada = estadoCitasRepository.findAll().stream()
                        .filter(e -> "Reprogramada".equalsIgnoreCase(e.getEstado()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("El estado 'Reprogramada' no está definido en el sistema."));  

                cita.setMedico(medico);
                cita.setFecha(dto.getNuevaFecha());
                cita.setHorainicio(dto.getNuevaHoraInicio());
                cita.setHorafin(dto.getNuevaHoraFin());
                cita.setEstadoCita(estadoReprogramada);
                cita.setMotivoCancelacion(null);
                cita.setFechaCancelacion(null);

        
                return citaRepository.save(cita);

        
    }
}
