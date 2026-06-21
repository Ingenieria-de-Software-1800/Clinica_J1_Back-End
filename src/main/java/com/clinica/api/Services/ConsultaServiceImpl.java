package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.UsuarioRepository;
import com.clinica.api.DTO.ConsultaDTO; 

import com.clinica.api.DTO.ConsultaDTO2;
import com.clinica.api.DTO.HistorialDTO;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.EspecialidadModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;

import lombok.RequiredArgsConstructor;

import com.clinica.api.Repository.MedicoRepository;


@Service
@RequiredArgsConstructor

public class ConsultaServiceImpl  implements ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final MedicoRepository medicoRepository;

    @Override
    @Transactional
    public ConsultaModel registrarConsulta(RegistroConsultaDTO dto) {
        // 1. Validamos que el expediente exista
        ExpedienteModel expediente = expedienteRepository.findById(dto.getIdExpediente())
            .orElseThrow(() -> new IllegalArgumentException("Error: El expediente indicado no existe."));

        // 2. Validamos que la cita exista
        CitaModel cita = citaRepository.findById(dto.getIdCita())
            .orElseThrow(() -> new IllegalArgumentException("Error: La cita médica indicada no existe."));

        // 3. Mapeamos los datos al modelo
        ConsultaModel nuevaConsulta = new ConsultaModel();
        nuevaConsulta.setExpediente(expediente);
        nuevaConsulta.setCita(cita);
        nuevaConsulta.setCampo(dto.getCampo());
        nuevaConsulta.setDiagnostico(dto.getDiagnostico());
        nuevaConsulta.setFecha(LocalDate.now()); // Registramos la fecha actual automáticamente

        // 4. Guardamos en la base de datos
        return consultaRepository.save(nuevaConsulta);
    }


        return toConsultaDTO2(consulta);
    }

    @Override
    public List<HistorialDTO> obtenerHistorial(UUID idEstudiante) {

        if (!estudianteRepository.existsById(idEstudiante)) {
            throw new ResourceNotFoundException(
                    "No existe un expediente para el estudiante con ID: " + idEstudiante);
        }
        List<ConsultaModel> consultas = consultaRepository.findByEstudiante_IdestudianteOrderByFechaHoraConsultaDesc(idEstudiante);

        return consultas.stream()
                .map(this::toHistorialDTO)
                .collect(Collectors.toList());
       
    }       
        
    //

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

    private HistorialDTO toHistorialDTO(ConsultaModel consulta) {

        String areaAtencion = tareaAtencion(consulta.getMedico());

        String nombreMedico = tnombreMedico(consulta.getMedico());

        return new HistorialDTO(
                consulta.getIdconsulta(),
                consulta.getFechaHoraConsulta(),
                areaAtencion,
                consulta.getDiagnostico(),
                nombreMedico
        );

     }

    private String tareaAtencion(UsuarioModel elMedico) {
        //
          if (elMedico == null) return "No especificada";

        // Buscamos el MedicoModel cuyo empleado.usuario coincida con el usuario dado
        return medicoRepository.findAll().stream()
                .filter(m -> m.getEmpleado() != null
                          && m.getEmpleado().getUsuario() != null
                          && m.getEmpleado().getUsuario().getIdusuario()
                             .equals(elMedico.getIdusuario()))
                .findFirst()
                .map(MedicoModel::getEspecialidad)
                .map(EspecialidadModel::getNombreespecialidad)
                .orElse("No especificada");
    }

    //
    private String tnombreMedico(UsuarioModel elMedico) {
        if (elMedico == null) return "";

        return medicoRepository.findAll().stream()
                .filter(m -> m.getEmpleado() != null
                          && m.getEmpleado().getUsuario() != null
                          && m.getEmpleado().getUsuario().getIdusuario()
                             .equals(elMedico.getIdusuario()))
                .findFirst()
                .map(m -> {
                    EmpleadoModel emp = m.getEmpleado();
                    if (emp == null || emp.getPersona() == null) return "";
                    PersonaModel p = emp.getPersona();
                    return p.getPrimerNombre() + " " + p.getPrimerApellido();
                })
                .orElse("");
    }
    
    }


