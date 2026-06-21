package com.clinica.api.Services;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.clinica.api.DTO.CitaDTO;
import com.clinica.api.DTO.CitaDTO2;
import com.clinica.api.DTO.AgendaDTO;
import com.clinica.api.Exceptions.HorarioNoDisponibleException;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.EstadoCitasModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.EstadoCitasRepository;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.UsuarioRepository;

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
    private final UsuarioRepository usuarioRepository;
    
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
        nuevaCita.setHoraInicio(dto.getHoraInicio());
        nuevaCita.setHoraFin(dto.getHoraFin());
        nuevaCita.setEstadoCita(estadoCita);

        return citaRepository.save(nuevaCita);
    }

@Override
public List<AgendaDTO> obtenerAgenda() {

    
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String correoMedico = auth.getName();

    UsuarioModel usuarioMedico = usuarioRepository
            .findByCorreoInstitucional(correoMedico)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "No se encontró el médico autenticado: " + correoMedico));

    // Filtrar solo las citas de HOY para ESE médico, ordenadas por hora
    List<CitaModel> citas = citaRepository
            .findByMedico_Empleado_Usuario_IdusuarioAndFechaOrderByHorainicioAsc(
                    usuarioMedico.getIdusuario(), LocalDate.now());

    return citas.stream().map(cita -> {
        EstudiantesModel estudiante = cita.getEstudiante();
        PersonaModel persona = (estudiante != null) ? estudiante.getPersona() : null;

        String nombrePaciente = (persona != null)
                ? persona.getPrimerNombre() + " " + persona.getPrimerApellido()
                : "";

        String numeroCuenta = (estudiante != null) ? estudiante.getNoCuenta() : "";

        return new AgendaDTO(
                cita.getIdcita(),
                cita.getHorainicio(),
                nombrePaciente,
                numeroCuenta,
                cita.getEstadoCita()  
        );
    }).collect(Collectors.toList());
}



}
