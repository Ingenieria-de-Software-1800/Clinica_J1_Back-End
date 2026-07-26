package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloExpedientes.AgendarSeguimientoRequestDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoAgendadoResponseDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Mappers.ModuloExpedientes.SeguimientoMapper;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloCitas.EstadoCitasRepository;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeguimientoServiceImpl implements SeguimientoService{

    private final ConsultaRepository consultaRepository;
    private final CitaRepository citaRepository;
    private final  EstadoCitasRepository estadoCitasRepository;
    private final SeguimientoMapper seguimientoMapper;
    private final MedicoRepository medicoRepository;


    @Override
    @Transactional// Cambiado a readOnly para optimizar memoria en consultas de solo lectura
    public List<SeguimientoResponseDTO> obtenerSeguimientosPendientes() {
        
        // Obtenemos las consultas (Spring JPA resolverá esto correctamente basado en el estado)
        List<ConsultaModel> consultasPendientes = consultaRepository
            .findByRequireSeguimientoTrueAndEstadoSeguimientoOrderByFechaSeguimientoAsc("PENDIENTE");

        return consultasPendientes.stream().map(consulta ->
            new SeguimientoResponseDTO(
                consulta.getIdConsultas(), // idConsultaOrigen para el Front-End
                seguimientoMapper.obtenerIdEstudiante(consulta),
                seguimientoMapper.obtenerNombrePaciente(consulta),
                seguimientoMapper.obtenerNumeroCuenta(consulta),
                seguimientoMapper.obtenerIdMedico(consulta),
                seguimientoMapper.obtenerNombreMedico(consulta),
                consulta.getFechaSeguimiento(),
                consulta.getDiagnostico()
            )
        ).collect(Collectors.toList());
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

    @Override
    public List<SeguimientoAgendadoResponseDTO> obtenerSeguimientosAgendados(String correoMedico) {

        MedicoModel medico = medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correoMedico)
                .orElseThrow(() -> new ResourceNotFoundException("Médico autenticado no encontrado."));

        List<CitaModel> citasDeSeguimiento = citaRepository
                .findByMedico_IdmedicoAndEsSeguimientoTrueAndEstadoCita_EstadoNotOrderByFechaAscHorainicioAsc(
                        medico.getIdmedico(), "Cancelada");

        return citasDeSeguimiento.stream()
                .map(cita -> new SeguimientoAgendadoResponseDTO(
                        cita.getIdcita(),
                        cita.getEstudiante().getPersona().getPrimerNombre() + " " +
                                cita.getEstudiante().getPersona().getPrimerApellido(),
                        cita.getEstudiante().getNoCuenta(),
                        cita.getFecha(),
                        cita.getHorainicio(),
                        cita.getEstadoCita() != null ? cita.getEstadoCita().getEstado() : "Sin estado"))
                .collect(Collectors.toList());
    }

}