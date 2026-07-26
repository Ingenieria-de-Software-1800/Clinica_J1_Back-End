package com.clinica.api.Services.ModuloCitas;


import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloCitas.CitaDTO;
import com.clinica.api.DTO.ModuloCitas.CitaResponseDTO;
import com.clinica.api.DTO.ModuloMedicos.AgendaDiariaDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloCitas.EstadoCitasRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final EstudianteRepository estudianteRepository;
    private final MedicoRepository medicoRepository;
    private final EstadoCitasRepository estadoCitasRepository;

    @Override
    @Transactional
    public CitaModel agendarCita(CitaDTO dto) {
        
        // 1. VALIDACIONES PRIMERO (Fail-Fast)
        if (!expedienteRepository.existsByEstudianteIdestudiante(dto.getIdEstudiante())) {
            throw new IllegalArgumentException("El estudiante no cuenta con un expediente creado. Debe crear el expediente primero.");
        }

        // Ajusta el nombre de este método según cómo lo tengas en tu Repository (ej. con o sin exclusión de "Cancelada")
        if (citaRepository.existsByMedico_IdmedicoAndFechaAndHorainicio(dto.getIdMedico(), dto.getFecha(), dto.getHoraInicio())) {
            throw new IllegalStateException("Horario no disponible para este profesional");
        }

        // 2. BÚSQUEDA DE DATOS (Solo llega aquí si pasó las validaciones)
        EstadoCitasModel estadoInicial = estadoCitasRepository.findByEstadoIgnoreCase("Agendado")
                .orElseThrow(() -> new IllegalStateException("Error interno: El estado 'Agendado' no existe en el catálogo de la base de datos."));

        EstudiantesModel estudiante = estudianteRepository.findById(dto.getIdEstudiante())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante indicado no existe."));
        
        MedicoModel medico = medicoRepository.findById(dto.getIdMedico())
                .orElseThrow(() -> new IllegalArgumentException("El profesional indicado no existe."));

        // 3. GUARDADO
        CitaModel nuevaCita = new CitaModel();
        nuevaCita.setEstudiante(estudiante);
        nuevaCita.setMedico(medico);
        nuevaCita.setFecha(dto.getFecha());
        nuevaCita.setHorainicio(dto.getHoraInicio());
        nuevaCita.setHorafin(dto.getHoraFin());
        nuevaCita.setEstadoCita(estadoInicial);
        nuevaCita.setMotivocancelacion("N/A"); 

        return citaRepository.save(nuevaCita);
    }

    @Override
    @Transactional(readOnly = true) // Optimiza el rendimiento bloqueando modificaciones en DB
    public List<AgendaDiariaDTO> obtenerAgendaDiaria(UUID idMedico, java.time.LocalDate fecha) {
        
        // 1. Validamos que el médico exista (Principio de Fail-Fast)
        if (!medicoRepository.existsById(idMedico)) {
            throw new IllegalArgumentException("El identificador del médico no es válido.");
        }

        // 2. Buscamos las citas en la base de datos (ya vienen filtradas y ordenadas por el Repository)
        List<CitaModel> citasDelDia = citaRepository.findByMedico_IdmedicoAndFechaOrderByHorainicioAsc(idMedico, fecha);

        // 3. Transformamos la lista de Entidades a lista de DTOs
        return citasDelDia.stream().map(cita -> {
            // Navegamos las relaciones para extraer datos del paciente
            String nombreCompleto = cita.getEstudiante().getPersona().getPrimerNombre() + " " +
                                    cita.getEstudiante().getPersona().getPrimerApellido();
            
            return new AgendaDiariaDTO(
                cita.getIdcita(),
                cita.getHorainicio(),
                cita.getHorafin(),
                nombreCompleto,
                cita.getEstudiante().getNoCuenta(),
                cita.getEstadoCita().getEstado(),
                Boolean.TRUE.equals(cita.getEsSeguimiento())
            );
        }).toList();
    }


    @Override
    @Transactional
    public CitaModel cancelarCita(java.util.UUID idCita, com.clinica.api.DTO.ModuloCitas.CancelarCitaDTO dto) {
        
        // 1. Buscar la cita existente
        CitaModel cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException("La cita médica especificada no existe."));

        // 2. Validar que la cita no esté cancelada previamente
        if ("Cancelada".equalsIgnoreCase(cita.getEstadoCita().getEstado())) {
            throw new IllegalStateException("La cita ya se encuentra cancelada en el sistema.");
        }

        // 3. Buscar el estado 'Cancelada' en el catálogo correspondiente
        EstadoCitasModel estadoCancelado = estadoCitasRepository.findByEstadoIgnoreCase("Cancelada")
                .orElseThrow(() -> new IllegalStateException("Error de configuración: El estado 'Cancelada' no existe en la base de datos."));

        // 4. Actualizar el estado y registrar el motivo de la cancelación
        cita.setEstadoCita(estadoCancelado);
        cita.setMotivocancelacion(dto.getMotivo());

        return citaRepository.save(cita);
    }

    //HU 37

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponseDTO> obtenerCitasPorExpediente(UUID idExpediente) {
        
        // 1. Buscamos el expediente en la base de datos
        //    (ResourceNotFoundException sí la resuelve GlobalExceptionHandler con 404;
        //    EntityNotFoundException de jakarta.persistence no tiene handler y daría 500 crudo)
        ExpedienteModel expediente = expedienteRepository.findById(idExpediente)
                .orElseThrow(() -> new ResourceNotFoundException("El expediente indicado no existe en el sistema."));

        // 2. Extraemos el ID del estudiante dueño de ese expediente
        UUID idEstudiante = expediente.getEstudiante().getIdestudiante();

        // 3. Solo citas desde hoy en adelante, de la más próxima a la más lejana (Criterio de Aceptación)
        List<CitaModel> citas = citaRepository
                .findByEstudiante_IdestudianteAndFechaGreaterThanEqualOrderByFechaAscHorainicioAsc(
                        idEstudiante, LocalDate.now());

        // 4. Transformamos a DTO (solo los 4 campos que pide el criterio de aceptación:
        //    id, fecha, hora de inicio y estado), controlando estrictamente valores nulos.
        return citas.stream()
                .map(cita -> new CitaResponseDTO(
                        cita.getIdcita(),
                        cita.getFecha(),
                        cita.getHorainicio(),
                        cita.getEstadoCita() != null ? cita.getEstadoCita().getEstado() : "Sin estado",
                        obtenerNombreMedico(cita.getMedico())))
                .toList();
    }

    private String obtenerNombreMedico(MedicoModel medico) {
        if (medico == null || medico.getEmpleado() == null || medico.getEmpleado().getPersona() == null) {
            return null;
        }
        var persona = medico.getEmpleado().getPersona();
        String nombre = (persona.getPrimerNombre() != null ? persona.getPrimerNombre() : "") + " " +
                        (persona.getPrimerApellido() != null ? persona.getPrimerApellido() : "");
        return nombre.trim().isEmpty() ? null : "Dr(a). " + nombre.trim();
    }

}