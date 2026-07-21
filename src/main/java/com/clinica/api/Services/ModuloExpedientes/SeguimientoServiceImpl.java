package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloExpedientes.AgendarSeguimientoRequestDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloCitas.EstadoCitasRepository;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeguimientoServiceImpl implements SeguimientoService{

    private final ConsultaRepository consultaRepository;
    private final CitaRepository citaRepository;
    private final  EstadoCitasRepository estadoCitasRepository;


    @Override
    @Transactional// Cambiado a readOnly para optimizar memoria en consultas de solo lectura
    public List<SeguimientoResponseDTO> obtenerSeguimientosPendientes() {
        
        // Obtenemos las consultas (Spring JPA resolverá esto correctamente basado en el estado)
        List<ConsultaModel> consultasPendientes = consultaRepository
            .findByRequireSeguimientoTrueAndEstadoSeguimientoOrderByFechaSeguimientoAsc("PENDIENTE");

        return consultasPendientes.stream().map(consulta -> {
            
            // =======================================================
            // 1. NAVEGACIÓN SEGURA: Datos del Paciente
            // =======================================================
            String nombrePaciente = "Paciente No Registrado";
            String noCuenta = "N/A";
            UUID idEstudiante = null;

            if (consulta.getExpediente() != null && consulta.getExpediente().getEstudiante() != null) {
                idEstudiante = consulta.getExpediente().getEstudiante().getIdestudiante();
                noCuenta = consulta.getExpediente().getEstudiante().getNoCuenta();
                
                if (consulta.getExpediente().getEstudiante().getPersona() != null) {
                    PersonaModel pPaciente = consulta.getExpediente().getEstudiante().getPersona();
                    nombrePaciente = (pPaciente.getPrimerNombre() != null ? pPaciente.getPrimerNombre() : "") + " " +
                                    (pPaciente.getPrimerApellido() != null ? pPaciente.getPrimerApellido() : "");
                }
            }

            // =======================================================
            // 2. NAVEGACIÓN SEGURA: Datos del Médico
            // =======================================================
            String nombreMedico = "Médico No Asignado";
            UUID idMedico = null;

            if (consulta.getCita() != null && consulta.getCita().getMedico() != null) {
                idMedico = consulta.getCita().getMedico().getIdmedico();
                
                if (consulta.getCita().getMedico().getEmpleado() != null && 
                    consulta.getCita().getMedico().getEmpleado().getPersona() != null) {
                    PersonaModel pMedico = consulta.getCita().getMedico().getEmpleado().getPersona();
                    nombreMedico = (pMedico.getPrimerNombre() != null ? pMedico.getPrimerNombre() : "") + " " +
                                (pMedico.getPrimerApellido() != null ? pMedico.getPrimerApellido() : "");
                }
            }

            // =======================================================
            // 3. RETORNO DEL DTO
            // =======================================================
            return new SeguimientoResponseDTO(
                consulta.getIdConsultas(), // idConsultaOrigen para el Front-End
                idEstudiante,
                nombrePaciente.trim(),
                noCuenta,
                idMedico,
                nombreMedico.trim(),
                consulta.getFechaSeguimiento(),
                consulta.getDiagnostico()
            );
        }).collect(Collectors.toList());
    }

    @Override
    public UUID agendarCitaDeSeguimiento(AgendarSeguimientoRequestDTO dto){
        
        //1 CONSULTA ORIGEN

        ConsultaModel consultaOrigen = consultaRepository.findById(dto.getIdConsultaOrigen())
        .orElseThrow(()-> new ResourceNotFoundException("La consulta de origen no existe."));

        if (!"PENDIENTE".equals(consultaOrigen.getEstadoSeguimiento())){
            throw new IllegalStateException("Esta consulta ya fue agendada o cancelada previamente.");
        }

        //2. CREAR CITA HERENDANDO DE ESTUDIANTE Y MEDICO
        CitaModel nuevaCita = new CitaModel();
        nuevaCita.setEstudiante(consultaOrigen.getExpediente().getEstudiante());
        nuevaCita.setMedico(consultaOrigen.getCita().getMedico());
        nuevaCita.setFecha(dto.getFecha());
        nuevaCita.setHorainicio(dto.getHoraInicio());
        nuevaCita.setHorafin(dto.getHoraFin());

        //BANDERAS PARA TRAZABILIDAD
        nuevaCita.setEsSeguimiento(true);
        nuevaCita.setConsultaOrigen(consultaOrigen);

        //ESTADO INICIAL DE LA CITA
        EstadoCitasModel estadoAgendado = estadoCitasRepository.findByEstadoIgnoreCase("Agendado")
        .orElseThrow(()-> new IllegalStateException("Estado 'Agendado' no configurado."));
        nuevaCita.setEstadoCita(estadoAgendado);

        CitaModel citaguardada = citaRepository.save(nuevaCita);

        //CAMBIAR ESTADO DE ORIGEN DE LA CONSULTA DE ORIGEN
        consultaOrigen.setEstadoSeguimiento("Agendado");
        consultaRepository.save(consultaOrigen);

        return citaguardada.getIdcita();

    }



}
