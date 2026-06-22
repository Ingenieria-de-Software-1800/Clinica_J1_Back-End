package com.clinica.api.Services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;
import com.clinica.api.Repository.ExpedienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsultaServiceImpl implements ConsultaService {

    // INVERSIÓN DE DEPENDENCIAS: Dependemos de las interfaces Repository, no de implementaciones
    private final ConsultaRepository consultaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final CitaRepository citaRepository;

    @Override
    @Transactional
    public ConsultaModel registrarAtencionMedica(AtencionMedicaDTO dto) {
        
        // 1. Vincular al Expediente y a la Cita validando su existencia (Criterio 2)
        ExpedienteModel expediente = expedienteRepository.findById(dto.getIdExpediente())
                .orElseThrow(() -> new IllegalArgumentException("El expediente indicado no existe en el sistema."));

        CitaModel cita = citaRepository.findById(dto.getIdCita())
                .orElseThrow(() -> new IllegalArgumentException("La cita médica indicada no existe."));

        // 2. Mapear la entidad
        ConsultaModel nuevaConsulta = new ConsultaModel();
        nuevaConsulta.setExpediente(expediente);
        nuevaConsulta.setCita(cita);
        nuevaConsulta.setCampo(dto.getCampo());
        
        // 3. Estructurar la Nota Clínica en el campo TEXT 'diagnostico' de la Base de Datos
        String notaClinica = String.format(
            "SÍNTOMAS: %s \nDIAGNÓSTICO: %s \nTRATAMIENTO: %s", 
            dto.getSintomas(), dto.getDiagnostico(), dto.getTratamiento()
        );
        nuevaConsulta.setDiagnostico(notaClinica);

        // 4. Asignar fecha automáticamente (Criterio 2)
        nuevaConsulta.setFecha(LocalDate.now());

        // 5. Guardar en Base de Datos
        return consultaRepository.save(nuevaConsulta);
    }


    // Añade este método a tu clase ConsultaServiceImpl
    @Override
    @Transactional(readOnly = true) // readOnly mejora el rendimiento en consultas SELECT
    public List<com.clinica.api.DTO.HistorialConsultaDTO> obtenerHistorialClinico(java.util.UUID idExpediente) {
        
        // 1. Validar que el expediente exista antes de hacer la búsqueda pesada
        if (!expedienteRepository.existsById(idExpediente)) {
            throw new IllegalArgumentException("El expediente indicado no existe en el sistema.");
        }

        // 2. Obtener la lista ordenada desde la base de datos
        List<com.clinica.api.Models.ConsultaModel> consultas = consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);

        // 3. Mapear de Modelos a DTOs
        return consultas.stream().map(consulta -> {
            
            // Navegamos por las llaves foráneas para armar el nombre del médico
            com.clinica.api.Models.PersonaModel personaMedico = consulta.getCita().getMedico().getEmpleado().getPersona();
            String nombreCompleto = personaMedico.getPrimerNombre() + " " + personaMedico.getPrimerApellido();

            return new com.clinica.api.DTO.HistorialConsultaDTO(
                    consulta.getFecha(),
                    consulta.getCampo(),
                    consulta.getDiagnostico(),
                    nombreCompleto
            );
        }).toList();
    }

}