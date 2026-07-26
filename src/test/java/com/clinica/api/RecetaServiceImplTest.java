package com.clinica.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.MedicamentoDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaDTO;
import com.clinica.api.DTO.ModuloMedicos.RecetaResponseDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloMedicos.MedicamentoModel;
import com.clinica.api.Models.ModuloMedicos.MedicamentoRecetaModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloMedicos.RecetaMedicaModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Models.ModuloUsuarios.UnidadModel;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicamentoRecetaRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicamentoRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Repository.ModuloMedicos.RecetaRepository;
import com.clinica.api.Services.ModuloMedicos.RecetaServiceImpl;

@ExtendWith(MockitoExtension.class)
class RecetaServiceImplTest {

    @Mock private ConsultaRepository consultaRepository;
    @Mock private MedicoRepository medicoRepository;
    @Mock private RecetaRepository recetaRepository;
    @Mock private MedicamentoRecetaRepository medicamentoRecetaRepository;
    @Mock private MedicamentoRepository medicamentoRepository;


    @InjectMocks
    private RecetaServiceImpl recetaService;

    private static final String CORREO_MEDICO = "medico.clinica@unah.hn";

    // ---------- Helpers ----------

    private RecetaDTO dtoConDosMedicamentos() {
        MedicamentoDTO m1 = new MedicamentoDTO("Paracetamol", "500mg cada 8 horas", new BigDecimal("500.00"));
        MedicamentoDTO m2 = new MedicamentoDTO("Ibuprofeno", "200mg cada 12 horas", new BigDecimal("200.00"));
        return new RecetaDTO(List.of(m1, m2));
    }

    private ConsultaModel consultaConEstudiante(UUID idConsulta, EstudiantesModel estudiante) {
        CitaModel cita = new CitaModel();
        cita.setEstudiante(estudiante);

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);
        consulta.setCita(cita);
        return consulta;
    }

    // ---------- Caso feliz ----------

    @Test
    void crearReceta_DatosCorrectos_PersisteRecetaMedicamentosYVinculos() {
        // Arrange
        UUID idConsulta = UUID.randomUUID();

        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setIdestudiante(UUID.randomUUID());

        ConsultaModel consulta = consultaConEstudiante(idConsulta, estudiante);

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(CORREO_MEDICO))
                .thenReturn(Optional.of(medico));

        // La receta guardada recibe un id simulado
        when(recetaRepository.save(any(RecetaMedicaModel.class))).thenAnswer(inv -> {
            RecetaMedicaModel r = inv.getArgument(0);
            if (r.getIdReceta() == null) r.setIdReceta(UUID.randomUUID());
            return r;
        });
        when(medicamentoRepository.save(any(MedicamentoModel.class))).thenAnswer(inv -> {
            MedicamentoModel m = inv.getArgument(0);
            if (m.getIdMedicamento() == null) m.setIdMedicamento(UUID.randomUUID());
            return m;
        });
        when(medicamentoRecetaRepository.save(any(MedicamentoRecetaModel.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        RecetaDTO dto = dtoConDosMedicamentos();

        // Act
        RecetaResponseDTO resultado = recetaService.crearReceta(idConsulta, dto, CORREO_MEDICO);

        // Assert
        assertNotNull(resultado);
        assertNotNull(resultado.getIdreceta());
        assertEquals(idConsulta, resultado.getIdConsulta());
        assertEquals(medico.getIdmedico(), resultado.getIdMedico());
        assertEquals(estudiante.getIdestudiante(), resultado.getIdEstudiante());
        assertEquals(LocalDate.now(), resultado.getFechaEmision());
        assertEquals(2, resultado.getMedicamentos().size());
        assertEquals("Paracetamol", resultado.getMedicamentos().get(0).getNombre());
        assertEquals("500mg cada 8 horas", resultado.getMedicamentos().get(0).getDosis());

        // 1 cabecera de receta, 2 medicamentos y 2 vínculos persistidos
        verify(recetaRepository, times(1)).save(any(RecetaMedicaModel.class));
        verify(medicamentoRepository, times(2)).save(any(MedicamentoModel.class));
        verify(medicamentoRecetaRepository, times(2)).save(any(MedicamentoRecetaModel.class));
    }

    // ---------- Consulta inexistente ----------

    @Test
    void crearReceta_ConsultaNoExiste_LanzaResourceNotFoundYNoPersisteNada() {
        UUID idConsulta = UUID.randomUUID();
        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.empty());

        RecetaDTO dto = dtoConDosMedicamentos();

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> recetaService.crearReceta(idConsulta, dto, CORREO_MEDICO));
        assertEquals("Consulta no encontrada", ex.getMessage());

        verify(recetaRepository, never()).save(any());
        verify(medicamentoRepository, never()).save(any());
        verify(medicamentoRecetaRepository, never()).save(any());
    }

    // ---------- Médico no asociado al usuario autenticado ----------

    @Test
    void crearReceta_MedicoNoEncontrado_LanzaResourceNotFound() {
        UUID idConsulta = UUID.randomUUID();
        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setIdestudiante(UUID.randomUUID());

        when(consultaRepository.findById(idConsulta))
                .thenReturn(Optional.of(consultaConEstudiante(idConsulta, estudiante)));
        when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(CORREO_MEDICO))
                .thenReturn(Optional.empty());

        RecetaDTO dto = dtoConDosMedicamentos();

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> recetaService.crearReceta(idConsulta, dto, CORREO_MEDICO));
        assertEquals("Médico no encontrado", ex.getMessage());

        verify(recetaRepository, never()).save(any());
    }

    // ---------- Consulta sin cita asociada ----------

    @Test
    void crearReceta_ConsultaSinCita_LanzaIllegalArgument() {
        UUID idConsulta = UUID.randomUUID();

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);
        consulta.setCita(null); // sin cita asociada

        lenient().when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        lenient().when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(CORREO_MEDICO))
                .thenReturn(Optional.of(medico));

        RecetaDTO dto = dtoConDosMedicamentos();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recetaService.crearReceta(idConsulta, dto, CORREO_MEDICO));
        assertEquals("Estudiante no encontrado para la consulta", ex.getMessage());

        verify(recetaRepository, never()).save(any());
    }

    // ---------- Cita sin estudiante asociado ----------

    @Test
    void crearReceta_CitaSinEstudiante_LanzaIllegalArgument() {
        UUID idConsulta = UUID.randomUUID();

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());

        CitaModel cita = new CitaModel();
        cita.setEstudiante(null); // sin estudiante asociado

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);
        consulta.setCita(cita);

        lenient().when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        lenient().when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(CORREO_MEDICO))
                .thenReturn(Optional.of(medico));

        RecetaDTO dto = dtoConDosMedicamentos();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recetaService.crearReceta(idConsulta, dto, CORREO_MEDICO));
        assertEquals("Estudiante no encontrado para la consulta", ex.getMessage());

        verify(recetaRepository, never()).save(any());
    }

    // ---------- Lista de medicamentos vacía ----------

    @Test
    void crearReceta_SinMedicamentos_LanzaIllegalArgument() {
        UUID idConsulta = UUID.randomUUID();
        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setIdestudiante(UUID.randomUUID());

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());

        lenient().when(consultaRepository.findById(idConsulta))
                .thenReturn(Optional.of(consultaConEstudiante(idConsulta, estudiante)));
        lenient().when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(CORREO_MEDICO))
                .thenReturn(Optional.of(medico));

        RecetaDTO dto = new RecetaDTO(List.of());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recetaService.crearReceta(idConsulta, dto, CORREO_MEDICO));

        assertEquals("La receta debe contener al menos un medicamento", ex.getMessage());
        verify(recetaRepository, never()).save(any());
    }

    // ---------- Lista de medicamentos null ----------

    @Test
    void crearReceta_MedicamentosNull_LanzaIllegalArgument() {
        UUID idConsulta = UUID.randomUUID();
        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setIdestudiante(UUID.randomUUID());

        MedicoModel medico = new MedicoModel();
        medico.setIdmedico(UUID.randomUUID());

        lenient().when(consultaRepository.findById(idConsulta))
                .thenReturn(Optional.of(consultaConEstudiante(idConsulta, estudiante)));
        lenient().when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(CORREO_MEDICO))
                .thenReturn(Optional.of(medico));

        RecetaDTO dto = new RecetaDTO(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recetaService.crearReceta(idConsulta, dto, CORREO_MEDICO));
        assertEquals("La receta debe contener al menos un medicamento", ex.getMessage());

        verify(recetaRepository, never()).save(any());
    }
     // ==========================================
    // PRUEBAS DE IMPRESION DE RECETA
    // ==========================================

    private RecetaMedicaModel recetaCompleta(UUID idReceta, UUID idConsulta, List<MedicamentoRecetaModel> detalles) {
        PersonaModel personaPaciente = new PersonaModel();
        personaPaciente.setPrimerNombre("Ana");
        personaPaciente.setPrimerApellido("Martinez");

        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setPersona(personaPaciente);
        estudiante.setNoCuenta("20211000123");

        PersonaModel personaMedico = new PersonaModel();
        personaMedico.setPrimerNombre("Carlos");
        personaMedico.setPrimerApellido("Rodriguez");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(personaMedico);

        EspecialidadModel especialidad = new EspecialidadModel();
        especialidad.setNombreespecialidad("Medicina General");

        MedicoModel medico = new MedicoModel();
        medico.setEmpleado(empleado);
        medico.setEspecialidad(especialidad);

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);
        consulta.setFecha(LocalDate.of(2026, 6, 1));
        consulta.setDiagnostico("Faringitis aguda");

        RecetaMedicaModel receta = new RecetaMedicaModel();
        receta.setIdReceta(idReceta);
        receta.setEstudiante(estudiante);
        receta.setMedico(medico);
        receta.setConsulta(consulta);
        receta.setFechaEmision(LocalDate.of(2026, 6, 1));
        receta.setDetallesReceta(detalles);
        return receta;
    }

    @Test
    void imprimirReceta_RecetaNoExiste_LanzaResourceNotFound() {
        UUID idReceta = UUID.randomUUID();
        when(recetaRepository.findFullById(idReceta)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> recetaService.imprimirReceta(idReceta));

        verify(consultaRepository, never()).findById(any());
    }

    @Test
    void imprimirReceta_ConRecetaYMedicamentos_RetornaDatosCompletos() {
        UUID idReceta = UUID.randomUUID();
        UUID idConsulta = UUID.randomUUID();

        UnidadModel unidadMg = new UnidadModel();
        unidadMg.setUnidad("Miligramos (mg)");
        MedicamentoModel amoxicilina = new MedicamentoModel();
        amoxicilina.setNombre("Amoxicilina 500mg");
        amoxicilina.setUnidad(unidadMg);

        MedicamentoRecetaModel detalle1 = new MedicamentoRecetaModel();
        detalle1.setMedicamento(amoxicilina);
        detalle1.setCantidad(new BigDecimal("10.00"));
        detalle1.setDosis("1 cada 8 horas");

        MedicamentoModel ibuprofeno = new MedicamentoModel();
        ibuprofeno.setNombre("Ibuprofeno 400mg");
        ibuprofeno.setUnidad(null);

        MedicamentoRecetaModel detalle2 = new MedicamentoRecetaModel();
        detalle2.setMedicamento(ibuprofeno);
        detalle2.setCantidad(new BigDecimal("6.00"));
        detalle2.setDosis("1 cada 12 horas");

        RecetaMedicaModel receta = recetaCompleta(idReceta, idConsulta, List.of(detalle1, detalle2));

        when(recetaRepository.findFullById(idReceta)).thenReturn(Optional.of(receta));

        ImprimirRecetaDTO documento = recetaService.imprimirReceta(idReceta);

        assertNotNull(documento);
        assertEquals("Ana Martinez", documento.getNombrePaciente());
        assertEquals("20211000123", documento.getNoCuentaPaciente());
        assertEquals("Carlos Rodriguez", documento.getNombreMedico());
        assertEquals("Medicina General", documento.getEspecialidadMedico());
        assertEquals("Faringitis aguda", documento.getNotaClinica());
        assertTrue(documento.isTieneReceta());
        assertEquals(2, documento.getMedicamentos().size());
        assertEquals("Amoxicilina 500mg", documento.getMedicamentos().get(0).getNombre());
        assertEquals("Miligramos (mg)", documento.getMedicamentos().get(0).getUnidad());
        assertEquals("1 cada 8 horas", documento.getMedicamentos().get(0).getDosis());
        assertEquals("Ibuprofeno 400mg", documento.getMedicamentos().get(1).getNombre());
        assertNull(documento.getMedicamentos().get(1).getUnidad());
    }

    @Test
    void imprimirReceta_SinDetallesDeMedicamentos_TieneRecetaFalseYListaVacia() {
        UUID idReceta = UUID.randomUUID();
        UUID idConsulta = UUID.randomUUID();

        RecetaMedicaModel receta = recetaCompleta(idReceta, idConsulta, Collections.emptyList());
        when(recetaRepository.findFullById(idReceta)).thenReturn(Optional.of(receta));

        ImprimirRecetaDTO documento = recetaService.imprimirReceta(idReceta);

        assertFalse(documento.isTieneReceta());
        assertTrue(documento.getMedicamentos().isEmpty());
    }
}