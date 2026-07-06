package com.clinica.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloExpedientes.AtencionMedicaDTO;
import com.clinica.api.DTO.ModuloExpedientes.HistorialConsultaDTO;
import com.clinica.api.DTO.ModuloMedicos.ImprimirRecetaDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloCitas.EstadoCitasModel;
import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicamentoModel;
import com.clinica.api.Models.ModuloMedicos.MedicamentoRecetaModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloMedicos.RecetaMedicaModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Models.ModuloUsuarios.UnidadModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloCitas.EstadoCitasRepository;
import com.clinica.api.Repository.ModuloExpedientes.ConsultaRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloMedicos.RecetaRepository;
import com.clinica.api.Services.ModuloExpedientes.ConsultaServiceImpl;
import com.clinica.api.Services.ModuloExpedientes.EstudianteInformacionService;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceImplTest {

    @Mock private ConsultaRepository consultaRepository;
    @Mock private ExpedienteRepository expedienteRepository;
    @Mock private CitaRepository citaRepository;
    @Mock private EstudianteInformacionService informacionService;
    @Mock private RecetaRepository recetaRepository;
    
    // NUEVA DEPENDENCIA MOCKEADA
    @Mock private EstadoCitasRepository estadoCitasRepository; 

    @InjectMocks
    private ConsultaServiceImpl consultaService;

    // ==========================================
    // PRUEBAS DE REGISTRO DE ATENCION MEDICA
    // ==========================================

    @Test
    void registrarAtencionMedica_DatosCorrectos_GuardaConsultaYActualizaInformacion() {
        // Arrange
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID()); 
        dto.setCampo("Medicina General");
        dto.setSintomas("Dolor de cabeza");
        dto.setDiagnostico("Migraña");
        dto.setTratamiento("Paracetamol");
        dto.setEstatura(new BigDecimal("1.75"));
        dto.setPeso(new BigDecimal("70.5"));
        dto.setDiabetes(false);
        dto.setDiasReposo(3);

        EstudiantesModel estudianteMock = new EstudiantesModel();
        estudianteMock.setIdestudiante(UUID.randomUUID());

        ExpedienteModel expedienteMock = new ExpedienteModel();
        expedienteMock.setEstudiante(estudianteMock);

        // Stubs con el tipo correcto
        lenient().when(expedienteRepository.findById(dto.getIdExpediente()))
                 .thenReturn(Optional.of(expedienteMock));
        lenient().when(citaRepository.findById(dto.getIdCita()))
                 .thenReturn(Optional.of(new CitaModel()));
        lenient().when(consultaRepository.existsByCita_Idcita(dto.getIdCita()))
                 .thenReturn(false);

        // STUB DE LA NUEVA REGLA DE NEGOCIO (Estado Atendida)
        EstadoCitasModel estadoAtendidaMock = new EstadoCitasModel();
        estadoAtendidaMock.setEstado("Atendida");
        lenient().when(estadoCitasRepository.findByEstadoIgnoreCase("Agendado"))
                 .thenReturn(Optional.of(estadoAtendidaMock));

        when(consultaRepository.save(any(ConsultaModel.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        // Act
        ConsultaModel resultado = consultaService.registrarAtencionMedica(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals(LocalDate.now(), resultado.getFecha());
        assertEquals(3, resultado.getDiasReposo(), "Debe asignar correctamente los días de reposo");

        verify(informacionService, times(1)).actualizarMetricas(estudianteMock, dto);
        verify(consultaRepository, times(1)).save(any(ConsultaModel.class));
        
        // Verificamos que la cita se haya actualizado en la base de datos
        verify(citaRepository, times(1)).save(any(CitaModel.class)); 
    }

    @Test
    void registrarAtencionMedica_CitaYaConsultada_LanzaExcepcion() {
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID()); 

        when(expedienteRepository.findById(dto.getIdExpediente()))
                .thenReturn(Optional.of(new ExpedienteModel()));
        when(citaRepository.findById(dto.getIdCita()))
                .thenReturn(Optional.of(new CitaModel()));
        when(consultaRepository.existsByCita_Idcita(dto.getIdCita()))
                .thenReturn(true);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> consultaService.registrarAtencionMedica(dto)
        );

        assertEquals("Error: Ya existe una consulta médica registrada para esta cita.",
                     excepcion.getMessage());
        verify(consultaRepository, never()).save(any());
        verify(informacionService, never()).actualizarMetricas(any(), any());
    }

    @Test
    void registrarAtencionMedica_ExpedienteNoExiste_LanzaExcepcionYNoGuardaNada() {
        AtencionMedicaDTO dto = new AtencionMedicaDTO();
        dto.setIdExpediente(UUID.randomUUID());
        dto.setIdCita(UUID.randomUUID());
        when(expedienteRepository.findById(dto.getIdExpediente()))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> consultaService.registrarAtencionMedica(dto)
        );

        assertEquals("El expediente indicado no existe.",
                     excepcion.getMessage());

        verify(informacionService, never()).actualizarMetricas(any(), any());
        verify(consultaRepository, never()).save(any());
    }

    // ==========================================
    // PRUEBAS DE HISTORIAL CLINICO 
    // ==========================================

    @Test
    void obtenerHistorialClinico_ConConsultas_RetornaListaTransformada() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Roberto");
        persona.setPrimerApellido("Gomez");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(persona);

        MedicoModel medico = new MedicoModel();
        medico.setEmpleado(empleado);

        CitaModel cita = new CitaModel();
        cita.setMedico(medico);

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(UUID.randomUUID());
        consulta.setFecha(LocalDate.of(2026, 5, 20));
        consulta.setCampo("Psicologia");
        consulta.setDiagnostico("Estres academico");
        consulta.setCita(cita);
        consulta.setDiasReposo(0);

        when(expedienteRepository.existsById(idExpediente)).thenReturn(true);
        when(consultaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente))
            .thenReturn(List.of(consulta));
        when(recetaRepository.findByConsulta_IdConsultas(consulta.getIdConsultas()))
            .thenReturn(Collections.emptyList());

        // Act
        List<HistorialConsultaDTO> resultado = consultaService.obtenerHistorialClinico(idExpediente);

        // Assert
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals(LocalDate.of(2026, 5, 20), resultado.get(0).getFecha());
        assertEquals("Roberto Gomez", resultado.get(0).getNombreMedico());
        
        verify(consultaRepository, times(1)).findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);
        verify(recetaRepository, times(1)).findByConsulta_IdConsultas(consulta.getIdConsultas());
    }

    @Test
    void obtenerHistorialClinico_ExpedienteNoExiste_LanzaException() {
        // Arrange
        UUID idExpediente = UUID.randomUUID();
        when(expedienteRepository.existsById(idExpediente)).thenReturn(false);

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class, 
            () -> consultaService.obtenerHistorialClinico(idExpediente)
        );

        assertEquals("El expediente indicado no existe en el sistema.", excepcion.getMessage());
        verify(consultaRepository, never()).findByExpediente_IdexpedienteOrderByFechaDesc(any());
    }

    // ==========================================
    // PRUEBAS DE IMPRESION DE RECETA
    // ==========================================

    private ConsultaModel consultaCompleta(UUID idConsulta, Integer diasReposo) {
        PersonaModel personaPaciente = new PersonaModel();
        personaPaciente.setPrimerNombre("Ana");
        personaPaciente.setPrimerApellido("Martinez");

        EstudiantesModel estudiante = new EstudiantesModel();
        estudiante.setPersona(personaPaciente);
        estudiante.setNoCuenta("20211000123");

        ExpedienteModel expediente = new ExpedienteModel();
        expediente.setEstudiante(estudiante);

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

        CitaModel cita = new CitaModel();
        cita.setMedico(medico);

        ConsultaModel consulta = new ConsultaModel();
        consulta.setIdConsultas(idConsulta);
        consulta.setExpediente(expediente);
        consulta.setCita(cita);
        consulta.setFecha(LocalDate.of(2026, 6, 1));
        return consulta;
    }

    @Test
    void generarDocumentoImpresion_ConsultaNoExiste_LanzaResourceNotFound() {
        UUID idConsulta = UUID.randomUUID();
        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> consultaService.imprimirReceta(idConsulta));

        verify(recetaRepository, never()).findByConsulta_IdConsultas(any());
    }

    @Test
    void generarDocumentoImpresion_ConRecetaYMedicamentos_RetornaDatosCompletos() {
        UUID idConsulta = UUID.randomUUID();
        ConsultaModel consulta = consultaCompleta(idConsulta, 3);

        // Medicamento CON unidad ya asignada por farmacia
        UnidadModel unidadMg = new UnidadModel();
        unidadMg.setUnidad("Miligramos (mg)");
        MedicamentoModel amoxicilina = new MedicamentoModel();
        amoxicilina.setNombre("Amoxicilina 500mg");
        amoxicilina.setUnidad(unidadMg);

        MedicamentoRecetaModel detalle1 = new MedicamentoRecetaModel();
        detalle1.setMedicamento(amoxicilina);
        detalle1.setCantidad(new BigDecimal("10.00"));
        detalle1.setDosis("1 cada 8 horas");

        // Medicamento SIN unidad todavia (farmacia aun no lo despacha)
        MedicamentoModel ibuprofeno = new MedicamentoModel();
        ibuprofeno.setNombre("Ibuprofeno 400mg");
        ibuprofeno.setUnidad(null);

        MedicamentoRecetaModel detalle2 = new MedicamentoRecetaModel();
        detalle2.setMedicamento(ibuprofeno);
        detalle2.setCantidad(new BigDecimal("6.00"));
        detalle2.setDosis("1 cada 12 horas");

        RecetaMedicaModel receta = new RecetaMedicaModel();
        receta.setDetallesReceta(List.of(detalle1, detalle2));

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        when(recetaRepository.findByConsulta_IdConsultas(idConsulta)).thenReturn(List.of(receta));

        ImprimirRecetaDTO documento = consultaService.imprimirReceta(idConsulta);

        assertNotNull(documento);
        assertEquals("Ana Martinez", documento.getNombrePaciente());
        assertEquals("20211000123", documento.getNoCuentaPaciente());
        assertEquals("Carlos Rodriguez", documento.getNombreMedico());
        assertEquals("Medicina General", documento.getEspecialidadMedico());
        assertTrue(documento.isTieneReceta());
        assertEquals(2, documento.getMedicamentos().size());
        assertEquals("Amoxicilina 500mg", documento.getMedicamentos().get(0).getNombre());
        assertEquals("Miligramos (mg)", documento.getMedicamentos().get(0).getUnidad());
        assertEquals("Ibuprofeno 400mg", documento.getMedicamentos().get(1).getNombre());
        assertNull(documento.getMedicamentos().get(1).getUnidad());
    }

    @Test
    void generarDocumentoImpresion_SinReceta_TieneRecetaFalseYListaVacia() {
        UUID idConsulta = UUID.randomUUID();
        ConsultaModel consulta = consultaCompleta(idConsulta, null);

        when(consultaRepository.findById(idConsulta)).thenReturn(Optional.of(consulta));
        when(recetaRepository.findByConsulta_IdConsultas(idConsulta)).thenReturn(Collections.emptyList());

        ImprimirRecetaDTO documento = consultaService.imprimirReceta(idConsulta);

        assertFalse(documento.isTieneReceta());
        assertTrue(documento.getMedicamentos().isEmpty());
    }
}