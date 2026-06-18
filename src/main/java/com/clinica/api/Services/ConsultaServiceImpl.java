package com.clinica.api.Services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.UsuarioRepository;
import com.clinica.api.DTO.ConsultaDTO; 

import com.clinica.api.DTO.ConsultaDTO2;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.ConsultaRepository;
import lombok.RequiredArgsConstructor;

import com.clinica.api.Exceptions.HorarioNoDisponibleException;


@Service
@RequiredArgsConstructor

public class ConsultaServiceImpl  implements ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public ConsultaDTO2 registrarConsulta(ConsultaDTO dto) {

        //validar que el estudiante exista en la base de datos
        EstudiantesModel estudiante = estudianteRepository
                .findById(dto.getIdEstudiante())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un expediente para el estudiante con ID: "
                        + dto.getIdEstudiante()));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correoMedico = auth.getName();

        UsuarioModel medico = usuarioRepository
                .findByCorreoInstitucional(correoMedico)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el médico autenticado: " + correoMedico));

         // Construir la entidad ConsultaModel a partir del DTO y las entidades relacionadas               
        ConsultaModel consulta = new ConsultaModel();
        consulta.setEstudiante(estudiante);
        consulta.setMedico(medico);
        consulta.setSintomas(dto.getSintomas());
        consulta.setDiagnostico(dto.getDiagnostico());
        consulta.setTratamiento(dto.getTratamiento());

        // Guardar la consulta en la base de datos
        consulta = consultaRepository.save(consulta);



        return toConsultaDTO2(consulta);
    }
        

    private ConsultaDTO2 toConsultaDTO2(ConsultaModel consulta) {

        EstudiantesModel estudiante = consulta.getEstudiante();
        PersonaModel persona = (estudiante != null) ? estudiante.getPersona() : null;
        String nombrePaciente = (persona != null)
        ? persona.getPrimerNombre() + " " + persona.getPrimerApellido()
        : "";

        return new ConsultaDTO2(
        consulta.getIdconsulta(),
        consulta.getEstudiante().getIdestudiante(),
        nombrePaciente,                 
        consulta.getSintomas(),
        consulta.getDiagnostico(),
        consulta.getTratamiento(),
        consulta.getEstadoConsulta(),
        consulta.getFechaHoraConsulta()
        );
    }

}
