package com.clinica.api;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.clinica.api.Mappers.ModuloAuditoria.LogMapper;
import com.clinica.api.Models.ModuloAuditoria.AuditoriaLogModel;
import com.clinica.api.Models.Enums.AuditoriaEnum;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloAuditoria.AuditoriaLogRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;
import com.clinica.api.Services.ModuloAuditoria.AuditoriaServiceImpl;
import com.clinica.api.DTO.ModuloAuditoria.AuditoriaLogResponseDTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceImplTest {

    @Mock
    private AuditoriaLogRepository auditLogRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LogMapper auditoriaLogMapper;

    @InjectMocks
    private AuditoriaServiceImpl auditoriaService;

    private AuditoriaLogModel registroDeEjemplo(UUID idUsuario) {
        AuditoriaLogModel log = new AuditoriaLogModel();
        log.setIdLog(UUID.randomUUID());
        log.setIdUsuario(idUsuario);
        log.setRol("ADMINISTRADOR");
        log.setAccion(AuditoriaEnum.LECTURA);
        log.setEntidadAfectada("Expediente");
        log.setIdEntidad(UUID.randomUUID());
        log.setFechaAcceso(LocalDateTime.of(2026, 6, 1, 10, 30));
        return log;
    }

    private UsuarioModel usuarioDeEjemplo(UUID id, String correo) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setIdusuario(id);
        usuario.setCorreoInstitucional(correo);
        return usuario;
    }

    @Test
    @SuppressWarnings("unchecked")
    void buscarConFiltros_DelegaEnRepositorioYMapeaCadaFilaConSuUsuario() {
        UUID idUsuario = UUID.randomUUID();
        AuditoriaLogModel log = registroDeEjemplo(idUsuario);
        UsuarioModel usuario = usuarioDeEjemplo(idUsuario, "admin@unah.hn");

        Pageable pageable = PageRequest.of(0, 20);
        Page<AuditoriaLogModel> paginaDeModelos = new PageImpl<>(List.of(log), pageable, 1);

        when(auditLogRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(paginaDeModelos);
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));

        AuditoriaLogResponseDTO dtoEsperado = new AuditoriaLogResponseDTO(
                log.getIdLog(), idUsuario, "admin@unah.hn", "ADMINISTRADOR",
                AuditoriaEnum.LECTURA, "Expediente", log.getIdEntidad(), log.getFechaAcceso());
        when(auditoriaLogMapper.toResponseDTO(log, usuario)).thenReturn(dtoEsperado);

        Page<AuditoriaLogResponseDTO> resultado = auditoriaService.buscarPorFiltros(
                "admin", null, null, null, pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals("admin@unah.hn", resultado.getContent().get(0).getCorreoInstitucional());
        assertEquals(AuditoriaEnum.LECTURA, resultado.getContent().get(0).getAccion());
    }

    @Test
    @SuppressWarnings("unchecked")
    void buscarConFiltros_UsuarioNoResoluble_MapeaConUsuarioNulo() {
        UUID idUsuario = UUID.randomUUID();
        AuditoriaLogModel log = registroDeEjemplo(idUsuario);

        Pageable pageable = PageRequest.of(0, 20);
        when(auditLogRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log), pageable, 1));
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.empty());

        AuditoriaLogResponseDTO dtoEsperado = new AuditoriaLogResponseDTO(
                log.getIdLog(), idUsuario, "Usuario no disponible", "ADMINISTRADOR",
                AuditoriaEnum.LECTURA, "Expediente", log.getIdEntidad(), log.getFechaAcceso());
        when(auditoriaLogMapper.toResponseDTO(log, null)).thenReturn(dtoEsperado);

        Page<AuditoriaLogResponseDTO> resultado = auditoriaService.buscarPorFiltros(
                null, null, null, AuditoriaEnum.LECTURA, pageable);

        assertEquals("Usuario no disponible", resultado.getContent().get(0).getCorreoInstitucional());
    }

    @Test
    @SuppressWarnings("unchecked")
    void exportarCsv_GeneraEncabezadoYFilaConDatosDelUsuario() {
        UUID idUsuario = UUID.randomUUID();
        AuditoriaLogModel log = registroDeEjemplo(idUsuario);
        UsuarioModel usuario = usuarioDeEjemplo(idUsuario, "medico@unah.hn");

        when(auditLogRepository.findAll(any(Specification.class))).thenReturn(List.of(log));
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));

        byte[] csv = auditoriaService.exportarCsv(null, null, null, null);
        String contenido = new String(csv, StandardCharsets.UTF_8);

        assertTrue(contenido.contains("ID Log,Usuario,Rol,Accion,Entidad Afectada,ID Entidad,Fecha Acceso"));
        assertTrue(contenido.contains(log.getIdLog().toString()));
        assertTrue(contenido.contains("medico@unah.hn"));
        assertTrue(contenido.contains("ADMINISTRADOR"));
        assertTrue(contenido.contains("LECTURA"));
        assertTrue(contenido.contains("Expediente"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void exportarCsv_UsuarioNoResoluble_UsaIdComoRespaldoEnLaFila() {
        UUID idUsuario = UUID.randomUUID();
        AuditoriaLogModel log = registroDeEjemplo(idUsuario);

        when(auditLogRepository.findAll(any(Specification.class))).thenReturn(List.of(log));
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.empty());

        byte[] csv = auditoriaService.exportarCsv(null, null, null, null);
        String contenido = new String(csv, StandardCharsets.UTF_8);

        assertTrue(contenido.contains(idUsuario.toString()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void exportarCsv_SinRegistros_SoloContieneElEncabezado() {
        when(auditLogRepository.findAll(any(Specification.class))).thenReturn(List.of());

        byte[] csv = auditoriaService.exportarCsv(null, null, null, null);
        String contenido = new String(csv, StandardCharsets.UTF_8);

        long cantidadDeLineas = contenido.lines().count();
        assertEquals(1, cantidadDeLineas);
        assertTrue(contenido.contains("ID Log,Usuario,Rol,Accion,Entidad Afectada,ID Entidad,Fecha Acceso"));
    }
}