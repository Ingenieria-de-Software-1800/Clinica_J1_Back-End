package com.clinica.api.Services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.MedicoAuthDTO;
import com.clinica.api.DTO.ObtenerMedicoDTO;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Repository.MedicoRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicoServiceImpl implements MedicoService {
    
    private final MedicoRepository medicoRepository;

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
}
