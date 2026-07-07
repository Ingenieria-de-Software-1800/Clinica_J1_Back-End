package com.clinica.api.Services.ModuloExpedientes;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.HistorialConsultaDTO;
import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloMedicos.RecetaMedicaModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloCitas.EstadoCitasRepository;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloMedicos.RecetaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsultaServiceImpl implements ConsultaService {

//PARA IMPRIMIR LA RECETA
    private static final String CLINICA_NOMBRE = "Área de Salud UNAH";
    private static final String CLINICA_DIRECCION = "Universidad Nacional AUTONOMA DE HONDURAS, CU, Tegucigalpa";
    private static final String CLINICA_TELEFONO = "+504 2799-0000";


    // INVERSIÓN DE DEPENDENCIAS: Dependemos de las interfaces Repository, no de implementaciones
    private final ConsultaRepository consultaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final CitaRepository citaRepository;
    private final EstudianteInformacionService informacionService;
    private final RecetaRepository recetaRepository;

    private final EstadoCitasRepository estadoCitasRepository;

@Override
    @Transactional
    public ConsultaModel registrarAtencionMedica(AtencionMedicaDTO dto) {
        
        // 1. Validar Expediente y Cita
        ExpedienteModel expediente = expedienteRepository.findById(dto.getIdExpediente())
                .orElseThrow(() -> new IllegalArgumentException("El expediente indicado no existe."));

        CitaModel cita = citaRepository.findById(dto.getIdCita())
                .orElseThrow(() -> new IllegalArgumentException("La cita médica indicada no existe."));

        // Validación de duplicidad
        if (consultaRepository.existsByCita_Idcita(dto.getIdCita())) {
            throw new IllegalArgumentException("Error: Ya existe una consulta médica registrada para esta cita.");
        }

        // ==========================================================
        // 2. ACTUALIZAR O CREAR INFORMACIÓN FÍSICA (DELEGADO)
        // ==========================================================
        EstudiantesModel estudiante = expediente.getEstudiante();
        informacionService.actualizarMetricas(estudiante, dto); // La magia ocurre en la otra clase

        // ==========================================================
        // 3. Crear Consulta Médica
        // ==========================================================
        ConsultaModel nuevaConsulta = new ConsultaModel();
        nuevaConsulta.setExpediente(expediente);
        nuevaConsulta.setCita(cita);
        nuevaConsulta.setCampo(dto.getCampo());

        // Funcionalidad para dias de reposo
        nuevaConsulta.setDiasReposo(dto.getDiasReposo() != null ? dto.getDiasReposo() : 0);
        
        String notaClinica = String.format(
            "SÍNTOMAS: %s \nDIAGNÓSTICO: %s \nTRATAMIENTO: %s", 
            dto.getSintomas(), dto.getDiagnostico(), dto.getTratamiento()
        );
        nuevaConsulta.setDiagnostico(notaClinica);
        nuevaConsulta.setFecha(LocalDate.now());

        // ==========================================================
        // 4. Guardar Consulta
        // ==========================================================
        ConsultaModel consultaGuardada = consultaRepository.save(nuevaConsulta);

        // ==========================================================
        // 5. Marcar la Cita como Atendida
        // ==========================================================
        EstadoCitasModel estadoAtendida = estadoCitasRepository.findByEstadoIgnoreCase("Agendado")
            .orElseGet(() -> estadoCitasRepository.findByEstadoIgnoreCase("Confirmada")
            .orElseThrow(() -> new IllegalStateException("Estado 'Agendado' o 'Confirmada' no existe en la base de datos.")));
        
        cita.setEstadoCita(estadoAtendida);
        citaRepository.save(cita); // Actualizamos el estado en la base de datos

        return consultaGuardada;
    }

    //Comentario para pruebas
@Override
    @Transactional(readOnly = true)
    public List<HistorialConsultaDTO> obtenerHistorialClinico(UUID idExpediente) {
        
        if (!expedienteRepository.existsById(idExpediente)) {
            throw new ResourceNotFoundException("El expediente clínico indicado no existe en el sistema.");
        }

        List<ConsultaModel> consultas = consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);

        return consultas.stream().map(consulta -> {
            
            // Navegación segura contra NullPointerException para armar el nombre del médico
            String nombreMedico = "Médico no registrado";
            if (consulta.getCita() != null && 
                consulta.getCita().getMedico() != null && 
                consulta.getCita().getMedico().getEmpleado() != null && 
                consulta.getCita().getMedico().getEmpleado().getPersona() != null) {
                
                PersonaModel persona = consulta.getCita().getMedico().getEmpleado().getPersona();
                nombreMedico = (persona.getPrimerNombre() != null ? persona.getPrimerNombre() : "") + " " +
                               (persona.getPrimerApellido() != null ? persona.getPrimerApellido() : "");
                nombreMedico = nombreMedico.trim();
            }

            // Validación de existencia de recetas asociadas a esta consulta
            boolean tieneReceta = !recetaRepository.findByConsulta_IdConsultas(consulta.getIdConsultas()).isEmpty();

            return new HistorialConsultaDTO(
                consulta.getIdConsultas(),
                consulta.getFecha(),
                consulta.getCampo() != null ? consulta.getCampo() : "General",
                consulta.getDiagnostico(),
                nombreMedico,
                consulta.getDiasReposo() != null ? consulta.getDiasReposo() : 0,
                tieneReceta
            );
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public ImprimirRecetaDTO imprimirReceta(java.util.UUID idConsulta) {
        ConsultaModel consulta = consultaRepository.findById(idConsulta)
                .orElseThrow(() -> new ResourceNotFoundException("La consulta indicada no existe en el sistema."));

        List<RecetaMedicaModel> recetas = recetaRepository.findByConsulta_IdConsultas(idConsulta);
        List<ImprimirRecetaDTO.ImprimirMedicamentosDTO> medicamentos = recetas.stream()
                .filter(receta -> receta.getDetallesReceta() != null)
                .flatMap(receta -> receta.getDetallesReceta().stream())
                .map(detalle -> new ImprimirRecetaDTO.ImprimirMedicamentosDTO(
                        detalle.getMedicamento().getNombre(),
                        detalle.getCantidad(),
                        detalle.getMedicamento().getUnidad() != null
                                ? detalle.getMedicamento().getUnidad().getUnidad()
                                : null))
                .toList();

        EstudiantesModel estudiante = consulta.getExpediente() != null ? consulta.getExpediente().getEstudiante() : null;
        PersonaModel personaPaciente = estudiante != null ? estudiante.getPersona() : null;

        String nombrePaciente = "";
        if (personaPaciente != null) {
            nombrePaciente = (personaPaciente.getPrimerNombre() != null ? personaPaciente.getPrimerNombre() : "") + " " +
                             (personaPaciente.getPrimerApellido() != null ? personaPaciente.getPrimerApellido() : "");
            nombrePaciente = nombrePaciente.trim();
        }

        String noCuentaPaciente = estudiante != null ? estudiante.getNoCuenta() : "";

        MedicoModel medico = consulta.getCita() != null ? consulta.getCita().getMedico() : null;
        EmpleadoModel empleado = medico != null ? medico.getEmpleado() : null;
        PersonaModel personaMedico = empleado != null ? empleado.getPersona() : null;

        String nombreMedico = "";
        if (personaMedico != null) {
            nombreMedico = (personaMedico.getPrimerNombre() != null ? personaMedico.getPrimerNombre() : "") + " " +
                           (personaMedico.getPrimerApellido() != null ? personaMedico.getPrimerApellido() : "");
            nombreMedico = nombreMedico.trim();
        }

        return new ImprimirRecetaDTO(
                CLINICA_NOMBRE,
                CLINICA_DIRECCION,
                CLINICA_TELEFONO,
                nombrePaciente,
                noCuentaPaciente,
                nombreMedico,
                medico != null && medico.getEspecialidad() != null ? medico.getEspecialidad().getNombreespecialidad() : null,
                consulta.getIdConsultas(),
                consulta.getFecha(),
                !medicamentos.isEmpty(),
                medicamentos
        );
    }



}
