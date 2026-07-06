package com.clinica.api;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.DTO.ModuloMedicos.MedicoAuthDTO;
import com.clinica.api.DTO.ModuloMedicos.ObtenerMedicoDTO;
import com.clinica.api.Mappers.ModuloMedicos.MedicoMapper;
import com.clinica.api.Mappers.ModuloMedicos.TurnoHorarioMapper;
import com.clinica.api.Models.Enums.TurnoEnum;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Repository.ModuloUsuarios.EspecialidadRepository;
import com.clinica.api.Services.ModuloMedicos.HorarioMedicoService;
import com.clinica.api.Services.ModuloMedicos.MedicoServiceImpl;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class MedicoServiceImplTest {

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private EspecialidadRepository especialidadRepository;

    @Mock
    private HorarioMedicoService horarioMedicoService;

    // 👇 NUEVAS DEPENDENCIAS SIMULADAS (MOCKS)
    @Mock
    private MedicoMapper medicoMapper;

    @Mock
    private TurnoHorarioMapper turnoHorarioMapper;

    @InjectMocks
    private MedicoServiceImpl medicoService;

    @Captor
    private ArgumentCaptor<List<HorarioBloqueDTO>> bloquesCaptor;

    // ==========================================
    // TEST 1: obtenerTodosLosMedicos (Con datos)
    // ==========================================
    @Test
    void obtenerTodosLosMedicos_ConDatos_RetornaListaDeMedicos() {
        // 1. Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        PersonaModel persona1 = new PersonaModel();
        persona1.setPrimerNombre("Carlos");
        persona1.setPrimerApellido("Gomez");

        EmpleadoModel empleado1 = new EmpleadoModel();
        empleado1.setPersona(persona1);

        EspecialidadModel especialidad1 = new EspecialidadModel();
        especialidad1.setNombreespecialidad("Cardiología");

        MedicoModel medico1 = new MedicoModel();
        medico1.setIdmedico(id1);
        medico1.setEmpleado(empleado1);
        medico1.setEspecialidad(especialidad1);

        PersonaModel persona2 = new PersonaModel();
        persona2.setPrimerNombre("Ana");
        persona2.setPrimerApellido("Martinez");

        EmpleadoModel empleado2 = new EmpleadoModel();
        empleado2.setPersona(persona2);

        EspecialidadModel especialidad2 = new EspecialidadModel();
        especialidad2.setNombreespecialidad("Pediatría");

        MedicoModel medico2 = new MedicoModel();
        medico2.setIdmedico(id2);
        medico2.setEmpleado(empleado2);
        medico2.setEspecialidad(especialidad2);

        when(medicoRepository.findAllWithDetails()).thenReturn(Arrays.asList(medico1, medico2));
        
        // 👇 Entrenamiento del nuevo Mapper
        when(medicoMapper.obtenerNombreCompleto(medico1)).thenReturn("Carlos Gomez");
        when(medicoMapper.obtenerNombreCompleto(medico2)).thenReturn("Ana Martinez");

        // 2. Act
        List<ObtenerMedicoDTO> resultado = medicoService.obtenerTodosLosMedicos();

        // 3. Assert
        assertNotNull(resultado, "La lista devuelta no debe ser nula");
        assertEquals(2, resultado.size(), "Deberían retornar exactamente 2 médicos");
        assertEquals("Carlos Gomez", resultado.get(0).getNombreCompleto());
        assertEquals("Cardiología", resultado.get(0).getEspecialidad());
        assertEquals("Ana Martinez", resultado.get(1).getNombreCompleto());
        assertEquals("Pediatría", resultado.get(1).getEspecialidad());
        
        verify(medicoRepository, times(1)).findAllWithDetails();
        verify(medicoMapper, times(2)).obtenerNombreCompleto(any(MedicoModel.class));
    }

    // ==========================================
    // TEST 2: obtenerTodosLosMedicos (Sin datos)
    // ==========================================
    @Test
    void obtenerTodosLosMedicos_SinDatos_RetornaListaVacia() {
        // 1. Arrange
        when(medicoRepository.findAllWithDetails()).thenReturn(Collections.emptyList());

        // 2. Act
        List<ObtenerMedicoDTO> resultado = medicoService.obtenerTodosLosMedicos();

        // 3. Assert
        assertNotNull(resultado, "Incluso sin registros, la lista no debe ser nula");
        assertTrue(resultado.isEmpty(), "La lista de médicos debe estar vacía");
        
        verify(medicoRepository, times(1)).findAllWithDetails();
        verify(medicoMapper, never()).obtenerNombreCompleto(any());
    }

    // ==========================================
    // TEST 3: obtenerPerfilMedicoAutenticado (Éxito)
    // ==========================================
    @Test
    void obtenerPerfilMedicoAutenticado_ConCorreoValido_RetornaMedicoAuthDTO() {
        // 1. Arrange
        String correo = "carlos.gomez@clinica.com";
        UUID idMedico = UUID.randomUUID();

        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre("Carlos");
        persona.setPrimerApellido("Gomez");

        EmpleadoModel empleado = new EmpleadoModel();
        empleado.setPersona(persona);

        MedicoModel medicoMock = new MedicoModel();
        medicoMock.setIdmedico(idMedico);
        medicoMock.setEmpleado(empleado);

        when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correo))
            .thenReturn(java.util.Optional.of(medicoMock));
            
        // 👇 Entrenamiento del nuevo Mapper
        when(medicoMapper.obtenerNombreCompleto(medicoMock)).thenReturn("Carlos Gomez");

        // 2. Act
        MedicoAuthDTO resultado = medicoService.obtenerPerfilMedicoAutenticado(correo);

        // 3. Assert
        assertNotNull(resultado, "El DTO no debe ser nulo");
        assertEquals(idMedico, resultado.getIdMedico());
        assertEquals("Carlos Gomez", resultado.getNombreCompleto());
        
        verify(medicoRepository, times(1)).findByEmpleado_Usuario_CorreoInstitucional(correo);
    }

    // ==========================================
    // TEST 4: obtenerPerfilMedicoAutenticado (Excepción)
    // ==========================================
    @Test
    void obtenerPerfilMedicoAutenticado_CorreoInvalido_LanzaExcepcion() {
        // 1. Arrange
        String correo = "no.existe@clinica.com";

        when(medicoRepository.findByEmpleado_Usuario_CorreoInstitucional(correo))
            .thenReturn(java.util.Optional.empty());

        // 2. Act & 3. Assert
        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, 
            () -> medicoService.obtenerPerfilMedicoAutenticado(correo));
        
        assertEquals("No se encontró un perfil de médico asociado.", ex.getMessage());
        verify(medicoRepository, times(1)).findByEmpleado_Usuario_CorreoInstitucional(correo);
    }

    // ==========================================
    // TEST 5: registrarMedicoAsociado (Éxito y llamada a otro servicio)
    // ==========================================
    @Test
    void registrarMedicoAsociado_ConDatosValidos_RegistraYConfiguraHorario() {
        // 1. Arrange
        UUID idEspecialidad = UUID.randomUUID();
        TurnoEnum turno = TurnoEnum.MATUTINO; 

        EmpleadoModel empleadoMock = new EmpleadoModel();
        empleadoMock.setIdempleado(UUID.randomUUID());

        EspecialidadModel especialidadMock = new EspecialidadModel();
        especialidadMock.setIdespecialidad(idEspecialidad);

        MedicoModel medicoGuardado = new MedicoModel();
        UUID idMedicoGenerado = UUID.randomUUID();
        medicoGuardado.setIdmedico(idMedicoGenerado);
        medicoGuardado.setEmpleado(empleadoMock);
        medicoGuardado.setEspecialidad(especialidadMock);

        when(especialidadRepository.findById(idEspecialidad)).thenReturn(java.util.Optional.of(especialidadMock));
        when(medicoRepository.save(any(MedicoModel.class))).thenReturn(medicoGuardado);
        
        // 👇 Entrenamiento del TurnoHorarioMapper
        List<HorarioBloqueDTO> bloquesSimulados = Arrays.asList(
            new HorarioBloqueDTO(), new HorarioBloqueDTO(), new HorarioBloqueDTO(),
            new HorarioBloqueDTO(), new HorarioBloqueDTO()
        );
        when(turnoHorarioMapper.convertirTurnoABloques(turno)).thenReturn(bloquesSimulados);

        // 2. Act
        medicoService.registrarMedicoAsociado(empleadoMock, idEspecialidad, turno);

        // 3. Assert
        verify(especialidadRepository, times(1)).findById(idEspecialidad);
        verify(medicoRepository, times(1)).save(any(MedicoModel.class));
        verify(turnoHorarioMapper, times(1)).convertirTurnoABloques(turno);
        verify(horarioMedicoService, times(1)).configurarCuadricula(eq(idMedicoGenerado), bloquesCaptor.capture());

        List<HorarioBloqueDTO> bloquesPasados = bloquesCaptor.getValue();
        assertNotNull(bloquesPasados);
        assertEquals(5, bloquesPasados.size());
    }

    // ==========================================
    // TEST 6: registrarMedicoAsociado (Especialidad no encontrada)
    // ==========================================
    @Test
    void registrarMedicoAsociado_EspecialidadNoEncontrada_LanzaExcepcion() {
        // 1. Arrange
        UUID idEspecialidad = UUID.randomUUID();
        TurnoEnum turno = TurnoEnum.MATUTINO;
        EmpleadoModel empleadoMock = new EmpleadoModel();

        when(especialidadRepository.findById(idEspecialidad)).thenReturn(java.util.Optional.empty());

        // 2. Act & 3. Assert
        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, 
            () -> medicoService.registrarMedicoAsociado(empleadoMock, idEspecialidad, turno));
        
        assertEquals("La especialidad no existe.", ex.getMessage());

        verify(medicoRepository, never()).save(any(MedicoModel.class));
        verify(horarioMedicoService, never()).configurarCuadricula(any(), any());
        verify(turnoHorarioMapper, never()).convertirTurnoABloques(any());
    }
}
