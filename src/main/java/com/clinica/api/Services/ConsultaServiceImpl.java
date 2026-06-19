package com.clinica.api.Services;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.HistorialDTO;
import com.clinica.api.DTO.RegistroConsultaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;
import com.clinica.api.Repository.ExpedienteRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor

public class ConsultaServiceImpl  implements ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final CitaRepository citaRepository;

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


    @Override
    public List<HistorialDTO> obtenerHistorialPorExpediente(UUID idExpediente) {
        List<ConsultaModel> consultas = consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);

        return consultas.stream().map(consulta -> {
            // Navegamos por las relaciones para armar el nombre del médico
            PersonaModel personaMedico = consulta.getCita().getMedico().getEmpleado().getPersona();
            String nombreCompleto = personaMedico.getPrimerNombre() + " " + personaMedico.getPrimerApellido();

            return new HistorialDTO(
                consulta.getFecha(),
                consulta.getCampo(),
                consulta.getDiagnostico(),
                nombreCompleto
            );
        }).collect(Collectors.toList());
    }

}
