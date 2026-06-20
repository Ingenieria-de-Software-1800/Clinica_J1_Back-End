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
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.UsuarioRepository;

import com.clinica.api.Repository.MedicoRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class  CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;

    private final EstudianteRepository estudianteRepository;
    private final MedicoRepository medicoRepository;
    private final UsuarioRepository usuarioRepository;
    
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
        
        String nombrePaciente = (persona != null)
                ? persona.getPrimerNombre() + " " + persona.getPrimerApellido()
                : "";

        MedicoModel medico = cita.getMedico();
        
          String nombreMedico = "";
        if (medico != null) {
            EmpleadoModel empleado = medico.getEmpleado();
            if (empleado != null && empleado.getPersona() != null) {
                PersonaModel personaMedico = empleado.getPersona();
                nombreMedico = personaMedico.getPrimerNombre() + " "
                        + personaMedico.getPrimerApellido();
            }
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
