package com.clinica.api.Services.ModuloMedicos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.MedicamentoDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloMedicos.MedicamentoModel;
import com.clinica.api.Models.ModuloMedicos.MedicamentoRecetaModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloMedicos.RecetaMedicaModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicamentoRecetaRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicamentoRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Repository.ModuloMedicos.RecetaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecetaServiceImpl implements RecetaService {

    //PARA IMPRIMIR LA RECETA
    private static final String CLINICA_NOMBRE = "Área de Salud UNAH";
    private static final String CLINICA_DIRECCION = "Universidad Nacional AUTONOMA DE HONDURAS, CU, Tegucigalpa";
    private static final String CLINICA_TELEFONO = "+504 2799-0000";

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final RecetaRepository recetaRepository;
    private final MedicamentoRecetaRepository medicamentoRecetaRepository;
    private final MedicamentoRepository medicamentoRepository;

    @Override
    @Transactional
    public RecetaResponseDTO crearReceta(UUID idConsulta, RecetaDTO dto, String correoMedico) {

        ConsultaModel consulta = obtenerConsulta(idConsulta);
        validarSinRecetaPrevia(idConsulta);
        MedicoModel medico = obtenerMedico(correoMedico);
        EstudiantesModel estudiante = obtenerEstudianteDeLaConsulta(consulta);

        List<MedicamentoDTO> detalleMedicamentos = dto.getMedicamentos();
        if (detalleMedicamentos == null || detalleMedicamentos.isEmpty()) {
            throw new IllegalArgumentException("La receta debe contener al menos un medicamento");
        }

        RecetaMedicaModel receta = new RecetaMedicaModel();
        receta.setMedico(medico);
        receta.setEstudiante(estudiante);
        receta.setConsulta(consulta);
        receta.setFechaEmision(LocalDate.now());
        receta = guardarRecetaSinDuplicar(receta);

        List<RecetaResponseDTO.MedicamentoRecetaDTO> medicamentosReceta = new ArrayList<>();
        for (MedicamentoDTO medicamentoDTO : detalleMedicamentos) {
            medicamentosReceta.add(registrarDetalle(receta, medicamentoDTO));
        }

        return construirRespuesta(receta, medicamentosReceta);
    }

    // Evita que una misma consulta termine con más de una receta (lo que dejaba a
    // imprimirRecetaPorConsulta() eligiendo "la primera que encuentre" sin orden garantizado).
    private void validarSinRecetaPrevia(UUID idConsulta) {
        if (!recetaRepository.findByConsulta_IdConsultas(idConsulta).isEmpty()) {
            throw new IllegalStateException("Ya existe una receta registrada para esta consulta.");
        }
    }

    // FIX (condición de carrera / TOCTOU): validarSinRecetaPrevia() hace un
    // "check" y luego, más abajo, se hace el "use" (el INSERT). Entre esos dos
    // pasos, dos requests concurrentes para la misma consulta pueden pasar
    // ambos la validación antes de que cualquiera confirme su escritura.
    //
    // El respaldo real ante eso es el UniqueConstraint "uk_receta_consulta" a
    // nivel de base de datos. Este método traduce esa violación de integridad
    // (si el segundo INSERT choca con el constraint) en el mismo error de
    // negocio que ya usa el flujo normal, en vez de dejar escapar una
    // DataIntegrityViolationException cruda (500 genérico) o, peor, permitir
    // el duplicado si el constraint no llegara a existir en el esquema real.
    private RecetaMedicaModel guardarRecetaSinDuplicar(RecetaMedicaModel receta) {
        try {
            return recetaRepository.save(receta);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Ya existe una receta registrada para esta consulta.", ex);
        }
    }

    private ConsultaModel obtenerConsulta(UUID idConsulta) {
        return consultaRepository.findById(idConsulta)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta no encontrada"));
    }

    private MedicoModel obtenerMedico(String correoMedico) {
        return medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correoMedico)
                .orElseThrow(() -> new ResourceNotFoundException("Médico no encontrado"));
    }

    private EstudiantesModel obtenerEstudianteDeLaConsulta(ConsultaModel consulta) {
        // BUG ORIGINAL: "consulta.get.Cita()! =null" no es Java válido
        // (falta el nombre del getter y sobra el espacio en "!="). El
        // proyecto ni siquiera compilaba por esta línea.
        if (consulta.getCita() == null) {
            throw new IllegalArgumentException("Estudiante no encontrado para la consulta");
        }
        EstudiantesModel estudiante = consulta.getCita().getEstudiante();
        if (estudiante == null) {
            throw new IllegalArgumentException("Estudiante no encontrado para la consulta");
        }
        return estudiante;
    }

    /**
     * Crea el fármaco "libre" que dicta el médico y su vínculo (con dosis y
     * cantidad) a la receta. HU-16: el médico NO provee idUnidad ni
     * fechaVencimiento -eso es responsabilidad de farmacia al despachar el
     * lote físico-, así que esos campos quedan en null aquí.
     */
    private RecetaResponseDTO.MedicamentoRecetaDTO registrarDetalle(RecetaMedicaModel receta, MedicamentoDTO medicamentoDTO) {
        // Si el medicamento ya existe en el catálogo (por nombre) lo reutilizamos en vez de
        // insertar una fila nueva cada vez que un médico lo receta.
        MedicamentoModel medicamento = medicamentoRepository.findByNombreIgnoreCase(medicamentoDTO.getNombre())
                .orElseGet(() -> {
                    MedicamentoModel nuevo = new MedicamentoModel();
                    nuevo.setNombre(medicamentoDTO.getNombre());
                    nuevo.setUnidad(null);
                    nuevo.setFechaVencimiento(null);
                    return medicamentoRepository.save(nuevo);
                });

        MedicamentoRecetaModel medicamentoReceta = new MedicamentoRecetaModel();
        medicamentoReceta.setReceta(receta);
        medicamentoReceta.setMedicamento(medicamento);
        medicamentoReceta.setCantidad(medicamentoDTO.getCantidad());
        medicamentoReceta.setDosis(medicamentoDTO.getDosis());
        medicamentoRecetaRepository.save(medicamentoReceta);

        return new RecetaResponseDTO.MedicamentoRecetaDTO(
                medicamento.getIdMedicamento(),
                medicamento.getNombre(),
                medicamentoDTO.getDosis(),
                medicamentoDTO.getCantidad());
    }

    private RecetaResponseDTO construirRespuesta(RecetaMedicaModel receta, List<RecetaResponseDTO.MedicamentoRecetaDTO> medicamentosReceta) {
        return new RecetaResponseDTO(
                receta.getIdReceta(),
                receta.getConsulta().getIdConsultas(),
                receta.getMedico().getIdmedico(),
                receta.getEstudiante().getIdestudiante(),
                receta.getFechaEmision(),
                medicamentosReceta);
    }

    //print receta
    @Override
    @Transactional(readOnly = true)
    public ImprimirRecetaDTO imprimirReceta(java.util.UUID idReceta) {

        RecetaMedicaModel receta = recetaRepository.findById(idReceta)
                .orElseThrow(() -> new ResourceNotFoundException("La receta indicada no existe en el sistema."));

        ConsultaModel consulta = receta.getConsulta();

        List<MedicamentoRecetaModel> detalles = receta.getDetallesReceta() != null
                ? receta.getDetallesReceta()
                : List.of();

        List<ImprimirRecetaDTO.ImprimirMedicamentosDTO> medicamentos = detalles.stream()
                .map(detalle -> new ImprimirRecetaDTO.ImprimirMedicamentosDTO(
                        detalle.getMedicamento().getNombre(),
                        detalle.getCantidad(),
                        detalle.getMedicamento().getUnidad() != null
                                ? detalle.getMedicamento().getUnidad().getUnidad()
                                : null,
                        detalle.getDosis()))
                .toList();

        EstudiantesModel estudiante = receta.getEstudiante();
        PersonaModel personaPaciente = estudiante != null ? estudiante.getPersona() : null;

        String nombrePaciente = "";
        if (personaPaciente != null) {
            nombrePaciente = (personaPaciente.getPrimerNombre() != null ? personaPaciente.getPrimerNombre() : "") + " " +
                            (personaPaciente.getPrimerApellido() != null ? personaPaciente.getPrimerApellido() : "");
            nombrePaciente = nombrePaciente.trim();
        }

        String noCuentaPaciente = estudiante != null ? estudiante.getNoCuenta() : "";

        MedicoModel medico = receta.getMedico();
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
                consulta != null ? consulta.getIdConsultas() : null,
                receta.getFechaEmision(),
                !medicamentos.isEmpty(),
                consulta != null ? consulta.getDiagnostico() : null,
                medicamentos
        );
    }

    // Adaptador: el front envía el id de la CONSULTA (el único que conoce).
    // Se localiza la receta de esa consulta y se reutiliza imprimirReceta(idReceta).
    //
    // FIX: antes se hacía findByConsulta_IdConsultas(...).stream().findFirst(),
    // que toma el primer elemento de una lista SIN orden garantizado por SQL.
    
    @Override
    @Transactional(readOnly = true)
    public ImprimirRecetaDTO imprimirRecetaPorConsulta(UUID idConsulta) {
        RecetaMedicaModel receta = recetaRepository
                .findFirstByConsulta_IdConsultasOrderByFechaEmisionDesc(idConsulta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró una receta para esta consulta."));

        // Reutilizamos la lógica original, sin duplicarla.
        return this.imprimirReceta(receta.getIdReceta());
    }

    @Override
    @Transactional
    public void generarRecetaInterna(UUID idConsulta, List<MedicamentoDTO> medicamentos) {

        // 1. Reutilizamosmétodos privados existentes
        ConsultaModel consulta = obtenerConsulta(idConsulta);

        // FIX: este método (a diferencia de crearReceta) NO validaba que la
        // consulta ya tuviera una receta antes de crear otra. Era la vía por
        // la que se podían generar dos recetas para la misma consulta sin que
        // nada lo impidiera (p. ej. un reintento/doble submit al registrar la
        // atención médica). Se agrega la misma validación que usa crearReceta
        // para mantener la regla de negocio "1 consulta = 1 receta" uniforme
        // en ambas rutas de creación.
        validarSinRecetaPrevia(idConsulta);

        EstudiantesModel estudiante = obtenerEstudianteDeLaConsulta(consulta);

        // 2. Obtenemos el médico directamente de la cita (no ocupamos el correo)
        MedicoModel medico = consulta.getCita().getMedico();

        // 3. Crear cabecera de la receta
        RecetaMedicaModel receta = new RecetaMedicaModel();
        receta.setMedico(medico);
        receta.setEstudiante(estudiante);
        receta.setConsulta(consulta);
        receta.setFechaEmision(LocalDate.now());
        receta = guardarRecetaSinDuplicar(receta);

        // 4. Reutilizamos método registrarDetalle para guardar cada medicamento
        for (MedicamentoDTO medicamentoDTO : medicamentos) {
            registrarDetalle(receta, medicamentoDTO);
        }
    }

}