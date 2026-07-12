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
    @Transactional
    public List<SeguimientoResponseDTO> obtenerSeguimientosPendientes() {
        List<ConsultaModel> consultasPendientes = consultaRepository
        .findByRequireSeguimientoTrueAndEstadoSeguimientoOrderByFechaSeguimientoAsc("PENDIENTE");

        return consultasPendientes.stream().map(consulta ->{ ///STREAM PARA FILTRAR DATOS

                    PersonaModel personaPaciente = consulta.getExpediente().getEstudiante().getPersona();
                    String nombrePaciente = personaPaciente.getPrimerNombre() + " " + personaPaciente.getPrimerApellido();

                    PersonaModel personaMedico = consulta.getCita().getMedico().getEmpleado().getPersona();
                    String nombreMedico = personaMedico.getPrimerNombre() + " " + personaMedico.getPrimerApellido();

                    return new SeguimientoResponseDTO(
                        consulta.getIdConsultas(),
                        consulta.getExpediente().getEstudiante().getIdestudiante(),
                        nombrePaciente,
                        consulta.getExpediente().getEstudiante().getNoCuenta(),
                        consulta.getCita().getMedico().getIdmedico(),
                        nombreMedico,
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
        consultaOrigen.setEstadoSeguimiento("AGENDADO");
        consultaRepository.save(consultaOrigen);

        return citaguardada.getIdcita();

    }



}
