package com.clinica.api;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.clinica.api.Config.Auditoria;
import com.clinica.api.Models.Enums.AuditoriaEnum;
import com.clinica.api.Models.ModuloAuditoria.AuditoriaLogModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloAuditoria.AuditoriaLogRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuditoriaATest {

    @Mock
    private AuditoriaLogRepository auditLogRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private Auditoria aspecto;

    private static final String CORREO_OPERADOR = "recepcion@unah.hn";
    private static final UUID ID_USUARIO = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        aspecto = new Auditoria(auditLogRepository, usuarioRepository);
    }

    @AfterEach
    void limpiarContextoSeguridad() {
        // Evita que la autenticación de una prueba "se filtre" a la siguiente
        SecurityContextHolder.clearContext();
    }

    private void autenticarComo(String correo, String rol) {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                correo, null, List.of(new SimpleGrantedAuthority(rol)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private JoinPoint construirJoinPoint(Method metodo, Object[] argumentos, Object target) {
        MethodSignature firma = mock(MethodSignature.class);
        lenient().when(firma.getMethod()).thenReturn(metodo);

        JoinPoint joinPoint = mock(JoinPoint.class);
        lenient().when(joinPoint.getSignature()).thenReturn(firma);
        lenient().when(joinPoint.getArgs()).thenReturn(argumentos);
        lenient().when(joinPoint.getTarget()).thenReturn(target);
        return joinPoint;
    }

    // ---------- "Controller" de mentira, solo para tener Methods reales con anotaciones ----------
    static class FakeExpedienteController {

        @GetMapping
        public ResponseEntity<ExpedienteModel> buscar(UUID idExpediente) {
            return null;
        }

        @PostMapping
        public ResponseEntity<Map<String, Object>> crear() {
            return null;
        }

        @PatchMapping
        public ResponseEntity<String> actualizar(UUID idExpediente) {
            return null;
        }

        public String sinAnotacionDeRuta() {
            return null;
        }
    }

    @Test
    void registrarAcceso_SinAutenticacion_NoGuardaNada() throws NoSuchMethodException {
        Method metodo = FakeExpedienteController.class.getMethod("buscar", UUID.class);
        JoinPoint jp = construirJoinPoint(metodo, new Object[] { UUID.randomUUID() }, new FakeExpedienteController());

        aspecto.registrarAcceso(jp, ResponseEntity.ok(new ExpedienteModel()));

        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void registrarAcceso_UsuarioAutenticadoNoExisteEnBD_NoGuardaNada() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "RECEPCIONISTA");
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.empty());

        Method metodo = FakeExpedienteController.class.getMethod("buscar", UUID.class);
        JoinPoint jp = construirJoinPoint(metodo, new Object[] { UUID.randomUUID() }, new FakeExpedienteController());

        aspecto.registrarAcceso(jp, ResponseEntity.ok(new ExpedienteModel()));

        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void registrarAcceso_MetodoSinAnotacionDeMapeoHttp_NoGuardaNada() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "RECEPCIONISTA");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(ID_USUARIO);
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.of(usuario));

        Method metodo = FakeExpedienteController.class.getMethod("sinAnotacionDeRuta");
        JoinPoint jp = construirJoinPoint(metodo, new Object[] {}, new FakeExpedienteController());

        aspecto.registrarAcceso(jp, "cualquier resultado");

        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void registrarAcceso_GetMappingConUUIDEnArgumentos_RegistraLecturaConDatosCorrectos() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "RECEPCIONISTA");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(ID_USUARIO);
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.of(usuario));

        UUID idExpediente = UUID.randomUUID();
        Method metodo = FakeExpedienteController.class.getMethod("buscar", UUID.class);
        JoinPoint jp = construirJoinPoint(metodo, new Object[] { idExpediente }, new FakeExpedienteController());

        aspecto.registrarAcceso(jp, ResponseEntity.ok(new ExpedienteModel()));

        ArgumentCaptor<AuditoriaLogModel> captor = ArgumentCaptor.forClass(AuditoriaLogModel.class);
        verify(auditLogRepository).save(captor.capture());

        AuditoriaLogModel guardado = captor.getValue();
        assertEquals(ID_USUARIO, guardado.getIdUsuario());
        assertEquals("RECEPCIONISTA", guardado.getRol());
        assertEquals(AuditoriaEnum.LECTURA, guardado.getAccion());
        assertEquals("FakeExpediente", guardado.getEntidadAfectada());
        assertEquals(idExpediente, guardado.getIdEntidad());
        assertNotNull(guardado.getFechaAcceso());
    }

    @Test
    void registrarAcceso_PatchMapping_RegistraAccionEdicion() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "ADMINISTRADOR");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(ID_USUARIO);
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.of(usuario));

        UUID idExpediente = UUID.randomUUID();
        Method metodo = FakeExpedienteController.class.getMethod("actualizar", UUID.class);
        JoinPoint jp = construirJoinPoint(metodo, new Object[] { idExpediente }, new FakeExpedienteController());

        aspecto.registrarAcceso(jp, ResponseEntity.ok("actualizado"));

        ArgumentCaptor<AuditoriaLogModel> captor = ArgumentCaptor.forClass(AuditoriaLogModel.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(AuditoriaEnum.EDICION, captor.getValue().getAccion());
    }

    @Test
    void registrarAcceso_PostMappingConIdEnMapaDeRespuesta_ExtraeIdDelMapa() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "MEDICO");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(ID_USUARIO);
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.of(usuario));

        UUID idConsulta = UUID.randomUUID();
        Method metodo = FakeExpedienteController.class.getMethod("crear");
        JoinPoint jp = construirJoinPoint(metodo, new Object[] {}, new FakeExpedienteController());

        // Simula el patrón real de ConsultaController.registrarAtencionMedica:
        // no hay @PathVariable, el id viene en el Map del cuerpo de la respuesta.
        ResponseEntity<Map<String, Object>> respuesta = ResponseEntity.ok(
                Map.of("mensaje", "Consulta guardada exitosamente", "idConsulta", idConsulta));

        aspecto.registrarAcceso(jp, respuesta);

        ArgumentCaptor<AuditoriaLogModel> captor = ArgumentCaptor.forClass(AuditoriaLogModel.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(AuditoriaEnum.CREACION, captor.getValue().getAccion());
        assertEquals(idConsulta, captor.getValue().getIdEntidad());
    }

    @Test
    void registrarAcceso_SinIdEnArgumentos_ExtraeIdViaReflexionSobreGetterDelCuerpo() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "ADMINISTRADOR");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(ID_USUARIO);
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.of(usuario));

        // Simula p.ej. una búsqueda por número de cuenta (String, no UUID en los argumentos)
        Method metodo = FakeExpedienteController.class.getMethod("buscar", UUID.class);
        JoinPoint jp = construirJoinPoint(metodo, new Object[] { "20211000123" }, new FakeExpedienteController());

        UUID idEsperado = UUID.randomUUID();
        ExpedienteModel expediente = new ExpedienteModel();
        expediente.setIdexpediente(idEsperado);

        aspecto.registrarAcceso(jp, ResponseEntity.ok(expediente));

        ArgumentCaptor<AuditoriaLogModel> captor = ArgumentCaptor.forClass(AuditoriaLogModel.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(idEsperado, captor.getValue().getIdEntidad());
    }

    @Test
    void registrarAcceso_ResultadoSinIdResoluble_NoGuardaNada() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "ADMINISTRADOR");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(ID_USUARIO);
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.of(usuario));

        // Ej: una búsqueda por nombre que devuelve una LISTA; no hay un único id que auditar.
        Method metodo = FakeExpedienteController.class.getMethod("buscar", UUID.class);
        JoinPoint jp = construirJoinPoint(metodo, new Object[] { "Martinez" }, new FakeExpedienteController());

        aspecto.registrarAcceso(jp, ResponseEntity.ok(List.of(new ExpedienteModel(), new ExpedienteModel())));

        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void registrarAcceso_ErrorAlGuardarEnRepositorio_NoPropagaLaExcepcion() throws NoSuchMethodException {
        autenticarComo(CORREO_OPERADOR, "ADMINISTRADOR");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(ID_USUARIO);
        when(usuarioRepository.findByCorreoInstitucional(CORREO_OPERADOR)).thenReturn(Optional.of(usuario));
        when(auditLogRepository.save(any())).thenThrow(new RuntimeException("Fallo simulado de base de datos"));

        Method metodo = FakeExpedienteController.class.getMethod("buscar", UUID.class);
        JoinPoint jp = construirJoinPoint(metodo, new Object[] { UUID.randomUUID() }, new FakeExpedienteController());

        // La auditoría NUNCA debe tumbar la respuesta que ya recibió el usuario.
        assertDoesNotThrow(() -> aspecto.registrarAcceso(jp, ResponseEntity.ok(new ExpedienteModel())));
    }
}