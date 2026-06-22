package com.clinica.api.Services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.MedicoAuthDTO;
import com.clinica.api.DTO.ObtenerMedicoDTO;
import com.clinica.api.Models.EspecialidadModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Repository.EspecialidadRepository;
import com.clinica.api.Repository.MedicoRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicoServiceImpl implements MedicoService {
    
    private final MedicoRepository medicoRepository;
    private final EspecialidadRepository especialidadRepository;

    @Override
    @Transactional
    public List<ObtenerMedicoDTO> obtenerTodosLosMedicos() {
        
        List<MedicoModel> medicos = medicoRepository.findAll();

        return medicos.stream().map(medico -> {
            
            // 1. Armado del nombre navegando: Medico -> Empleado -> Persona
            String nombreCompleto = medico.getEmpleado().getPersona().getPrimerNombre() + " " +
                                    medico.getEmpleado().getPersona().getPrimerApellido();
            
            // 2. Armamos un string amigable para el horario
            String horario = medico.getHorainicio().toString() + " - " + medico.getHorafin().toString();
            
            return new ObtenerMedicoDTO(
                medico.getIdmedico(),
                nombreCompleto,
                medico.getEspecialidad().getNombreespecialidad(), 
                horario
            );
        }).collect(Collectors.toList());
    }


    @Override
    @Transactional
    public MedicoAuthDTO obtenerPerfilMedicoAutenticado(String correo) {
        
        // 1. Buscamos el registro del médico utilizando el correo del token
        MedicoModel medico = medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correo)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "No se encontró un perfil de médico asociado a este usuario."
                ));

        // 2. Extraemos el nombre navegando por las relaciones
        String nombreCompleto = medico.getEmpleado().getPersona().getPrimerNombre() + " " +
                                medico.getEmpleado().getPersona().getPrimerApellido();

        // 3. Retornamos el DTO
        return new MedicoAuthDTO(medico.getIdmedico(), nombreCompleto);
    }

    @Override
    @Transactional
    public void registrarMedicoAsociado(com.clinica.api.Models.EmpleadoModel empleado, java.util.UUID idEspecialidad, com.clinica.api.Models.Enums.TurnoEnum turno) {
        
        EspecialidadModel especialidad = especialidadRepository.findById(idEspecialidad)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("La especialidad médica seleccionada no existe."));

        com.clinica.api.Models.MedicoModel nuevoMedico = new com.clinica.api.Models.MedicoModel();
        nuevoMedico.setEmpleado(empleado);
        nuevoMedico.setEspecialidad(especialidad);
        nuevoMedico.setTurno(turno); // Guardamos "DIURNO" o "NOCTURNO" en la base de datos

        // Regla de Negocio: Asignación automática de horarios
        if (turno == com.clinica.api.Models.Enums.TurnoEnum.DIURNO) {
            nuevoMedico.setHorainicio(java.time.LocalTime.of(7, 0));
            nuevoMedico.setHorafin(java.time.LocalTime.of(13, 0));
        } else if (turno == com.clinica.api.Models.Enums.TurnoEnum.NOCTURNO) {
            nuevoMedico.setHorainicio(java.time.LocalTime.of(13, 0));
            nuevoMedico.setHorafin(java.time.LocalTime.of(19, 0));
        }

        medicoRepository.save(nuevoMedico);
    }
}
