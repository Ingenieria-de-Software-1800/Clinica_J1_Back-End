package com.clinica.api.Services.ModuloExpedientes;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.clinica.api.DTO.ModuloExpedientes.ConstanciaIncapacidadDTO;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentoServiceImpl implements DocumentoService{

    private final ConsultaRepository consultaRepository;

    @Override
    @Transactional
    public ConstanciaIncapacidadDTO generarConstanciaIncapacidadDTO (UUID idConsulta){
        
        // 1. Obtener la consulta
        ConsultaModel consulta = consultaRepository.findById(idConsulta)
                .orElseThrow(() -> new EntityNotFoundException("La consulta solicitada no existe."));

        // 2. VALIDACIÓN (Criterio de Aceptación 1): Solo si tiene días de reposo > 0
        if (consulta.getDiasReposo() == null || consulta.getDiasReposo() <= 0) {
            throw new IllegalStateException("No se puede emitir constancia: La consulta no tiene días de incapacidad asignados.");
        }

        // 3. Extraer entidades relacionadas
        EstudiantesModel estudiante = consulta.getExpediente().getEstudiante();
        PersonaModel personaEstudiante = estudiante.getPersona();
        
        MedicoModel medico = consulta.getCita().getMedico();
        PersonaModel personaMedico = medico.getEmpleado().getPersona();

        // 4. Formatear nombres
        String nombrePaciente = personaEstudiante.getPrimerNombre() + " " + personaEstudiante.getPrimerApellido();
        String nombreMedico = "Dr/Dra. " + personaMedico.getPrimerNombre() + " " + personaMedico.getPrimerApellido();

        // 5. Construir y retornar el DTO
        return ConstanciaIncapacidadDTO.builder()
                .tituloDocumento("CONSTANCIA MÉDICA DE INCAPACIDAD")
                .fechaEmision(LocalDate.now())
                .pacienteNombreCompleto(nombrePaciente)
                .numeroCuenta(estudiante.getNoCuenta())
                .carrera(estudiante.getCarrera()) // Navegación a la carrera
                .diagnosticoOficial(consulta.getDiagnostico())
                .diasReposo(consulta.getDiasReposo())
                .fechaReincorporacion(consulta.getFecha().plusDays(consulta.getDiasReposo())) // Lógica útil
                .medicoNombreCompleto(nombreMedico)
                .especialidadMedico(medico.getEspecialidad().getNombreespecialidad())
                .build();


    }

}
