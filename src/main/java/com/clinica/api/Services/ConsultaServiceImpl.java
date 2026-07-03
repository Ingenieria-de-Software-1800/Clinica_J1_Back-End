package com.clinica.api.Services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.AtencionMedicaDTO;
import com.clinica.api.DTO.ImprimirRecetaDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.CitaModel;
import com.clinica.api.Models.ConsultaModel;
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Models.RecetaMedicaModel;
import com.clinica.api.Repository.CitaRepository;
import com.clinica.api.Repository.ConsultaRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Repository.RecetaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsultaServiceImpl implements ConsultaService {

//PARA IMPRIMIR LA RECETA
    private static final String CLINICA_NOMBRE = "Área de Salud UNAG";
    private static final String CLINICA_DIRECCION = "Universidad Nacional de Agricultura, Catacamas, Olancho";
    private static final String CLINICA_TELEFONO = "+504 2799-0000";


    // INVERSIÓN DE DEPENDENCIAS: Dependemos de las interfaces Repository, no de implementaciones
    private final ConsultaRepository consultaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final CitaRepository citaRepository;
    private final EstudianteInformacionService informacionService;
    private final RecetaRepository recetaRepository;

@Override
    @Transactional
    public ConsultaModel registrarAtencionMedica(AtencionMedicaDTO dto) {
        
        // 1. Validar Expediente y Cita
        ExpedienteModel expediente = expedienteRepository.findById(dto.getIdExpediente())
                .orElseThrow(() -> new IllegalArgumentException("El expediente indicado no existe."));

        CitaModel cita = citaRepository.findById(dto.getIdCita())
                .orElseThrow(() -> new IllegalArgumentException("La cita médica indicada no existe."));

        //Validación de duplicidad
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

        // 4. Guardar Consulta
        return consultaRepository.save(nuevaConsulta);
    }   
    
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
                    consulta.getIdConsultas(),
                    consulta.getFecha(),
                    consulta.getCampo(),
                    consulta.getDiagnostico(),
                    nombreCompleto
            );
        }).toList();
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
