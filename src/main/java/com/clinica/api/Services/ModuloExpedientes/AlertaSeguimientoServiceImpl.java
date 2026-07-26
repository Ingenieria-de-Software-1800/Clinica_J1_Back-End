package com.clinica.api.Services.ModuloExpedientes;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloExpedientes.AlertaSeguimientoResponseDTO;
import com.clinica.api.DTO.ModuloExpedientes.SeguimientoAtencionResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Mappers.ModuloExpedientes.SeguimientoMapper;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.SeguimientoAtencionModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloExpedientes.SeguimientoAtencionRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AlertaSeguimientoServiceImpl implements AlertaSeguimientoService {

 private static final String ESTADO_CANCELADA = "Cancelada";
 
    private final ConsultaRepository consultaRepository;
    private final CitaRepository citaRepository;
    private final SeguimientoAtencionRepository seguimientoAtencionRepository;
    private final MedicoRepository medicoRepository;
    private final SeguimientoMapper seguimientoMapper;
 
    @Override
    @Transactional
    public List<AlertaSeguimientoResponseDTO> obtenerAlertasActivas(String correoMedico) {
 
        MedicoModel medico = obtenerMedicoAutenticado(correoMedico);
        LocalDate hoy = LocalDate.now();
 
        // 1) Candidatos: seguimientos del médico ya vencidos (método derivado).
        List<ConsultaModel> candidatas = consultaRepository
                .findByRequireSeguimientoTrueAndFechaSeguimientoBeforeAndCita_Medico_IdmedicoOrderByFechaSeguimientoAsc(
                        hoy, medico.getIdmedico());
 
        // 2) Se descartan los que ya tienen una cita nueva válida o ya fueron atendidos.
        return candidatas.stream()
                .filter(consulta -> !pacienteYaRegistroCitaValida(consulta))
                .filter(consulta -> !yaFueAtendida(consulta))
                .map(consulta -> mapearAAlerta(consulta, hoy))
                .collect(Collectors.toList());
    }
 
    @Override
    @Transactional
    public void marcarAlertaComoAtendida(UUID idConsultaOrigen, String correoMedico, String observacion) {
 
        MedicoModel medico = obtenerMedicoAutenticado(correoMedico);
 
        ConsultaModel consulta = consultaRepository.findById(idConsultaOrigen)
                .orElseThrow(() -> new ResourceNotFoundException("La consulta de origen no existe."));
 
        // Autorización de propiedad: el médico solo puede atender alertas de SUS pacientes.
        UUID idMedicoDueno = seguimientoMapper.obtenerIdMedico(consulta);
        if (idMedicoDueno == null || !idMedicoDueno.equals(medico.getIdmedico())) {
            throw new ResourceNotFoundException("La alerta no pertenece al médico autenticado.");
        }
 
        // Idempotencia: si ya fue atendida, no se crea un segundo registro.
        if (yaFueAtendida(consulta)) {
            return;
        }
 
        SeguimientoAtencionModel atencion = new SeguimientoAtencionModel();
        atencion.setConsultaOrigen(consulta);
        atencion.setMedicoAtendio(medico);
        atencion.setFechaAtencion(LocalDate.now());
        atencion.setObservacion(observacion);
 
        // El histórico del seguimiento (estadoSeguimiento, fechaSeguimiento) NO se toca.
        seguimientoAtencionRepository.save(atencion);
    }
 
    @Override
    @Transactional(readOnly = true)
    public List<SeguimientoAtencionResponseDTO> obtenerHistorialAtenciones(String correoMedico) {

        MedicoModel medico = obtenerMedicoAutenticado(correoMedico);

        return seguimientoAtencionRepository
                .findByMedicoAtendio_IdmedicoOrderByFechaAtencionDesc(medico.getIdmedico())
                .stream()
                .map(atencion -> new SeguimientoAtencionResponseDTO(
                        atencion.getIdAtencion(),
                        atencion.getConsultaOrigen().getIdConsultas(),
                        seguimientoMapper.obtenerNombrePaciente(atencion.getConsultaOrigen()),
                        atencion.getFechaAtencion(),
                        atencion.getObservacion()))
                .collect(Collectors.toList());
    }

    // ¿El paciente ya registró una cita de seguimiento válida (no cancelada) a
    // partir de esta consulta? Si una cita de seguimiento se cancela, deja de
    // contar y la alerta reaparece (cierra el vacío de HU-19).
    private boolean pacienteYaRegistroCitaValida(ConsultaModel consulta) {
        return citaRepository.existsByConsultaOrigen_IdConsultasAndEstadoCita_EstadoNot(
                consulta.getIdConsultas(), ESTADO_CANCELADA);
    }
 
    // ¿El médico ya marcó esta alerta como atendida?
    private boolean yaFueAtendida(ConsultaModel consulta) {
        return seguimientoAtencionRepository.existsByConsultaOrigen_IdConsultas(
                consulta.getIdConsultas());
    }
 
    private MedicoModel obtenerMedicoAutenticado(String correoMedico) {
        return medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correoMedico)
                .orElseThrow(() -> new ResourceNotFoundException("Médico autenticado no encontrado."));
    }
 
    private AlertaSeguimientoResponseDTO mapearAAlerta(ConsultaModel consulta, LocalDate hoy) {
 
        long diasAtraso = ChronoUnit.DAYS.between(consulta.getFechaSeguimiento(), hoy);
 
        return new AlertaSeguimientoResponseDTO(
                consulta.getIdConsultas(),
                seguimientoMapper.obtenerIdEstudiante(consulta),
                seguimientoMapper.obtenerNombrePaciente(consulta),
                seguimientoMapper.obtenerNumeroCuenta(consulta),
                seguimientoMapper.obtenerIdMedico(consulta),
                seguimientoMapper.obtenerNombreMedico(consulta),
                consulta.getFechaSeguimiento(),
                diasAtraso,
                consulta.getDiagnostico()
        );
    }

}