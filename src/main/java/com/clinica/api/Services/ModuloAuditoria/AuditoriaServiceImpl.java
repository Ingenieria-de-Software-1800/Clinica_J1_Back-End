package com.clinica.api.Services.ModuloAuditoria;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloAuditoria.AuditoriaLogResponseDTO;
import com.clinica.api.Mappers.ModuloAuditoria.LogMapper;
import com.clinica.api.Models.Enums.AuditoriaEnum;
import com.clinica.api.Models.ModuloAuditoria.AuditoriaLogModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloAuditoria.AuditoriaLogRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditoriaServiceImpl implements AuditoriaService {
    
    private final AuditoriaLogRepository auditLogRepository;
    private final UsuarioRepository usuarioRepository;
    private final LogMapper auditLogMapper;

    private static final DateTimeFormatter CSV_FECHA_FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional(readOnly = true)
    public Page<AuditoriaLogResponseDTO> buscarPorFiltros(String correoUsuario, LocalDate desde, LocalDate hasta,
            AuditoriaEnum accion, Pageable pageable) {

        Specification<AuditoriaLogModel> filtro = construirFiltro(correoUsuario, desde, hasta, accion);
        Page<AuditoriaLogModel> pagina = auditLogRepository.findAll(filtro, pageable);

        // Resolvemos los correos de los usuarios involucrados en un solo lote,
        // en vez de una consulta por cada fila (evita N+1).
        Map<UUID, UsuarioModel> usuariosPorId = resolverUsuarios(pagina.getContent());

        return pagina.map(log -> auditLogMapper.toResponseDTO(log, usuariosPorId.get(log.getIdUsuario())));
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportarCsv(String correoUsuario, LocalDate desde, LocalDate hasta, AuditoriaEnum accion) {

        Specification<AuditoriaLogModel> filtro = construirFiltro(correoUsuario, desde, hasta, accion);
        List<AuditoriaLogModel> registros = auditLogRepository.findAll(filtro);

        Map<UUID, UsuarioModel> usuariosPorId = resolverUsuarios(registros);

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        // BOM UTF-8 para que Excel reconozca acentos correctamente
        salida.writeBytes(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });

        try (PrintWriter writer = new PrintWriter(salida, true, StandardCharsets.UTF_8)) {
            writer.println("ID Log,Usuario,Rol,Accion,Entidad Afectada,ID Entidad,Fecha Acceso");
            for (AuditoriaLogModel log : registros) {
                UsuarioModel usuario = usuariosPorId.get(log.getIdUsuario());
                String correo = usuario != null ? usuario.getCorreoInstitucional() : log.getIdUsuario().toString();
                writer.println(String.join(",",
                        log.getIdLog().toString(),
                        escaparCsv(correo),
                        escaparCsv(log.getRol()),
                        log.getAccion().name(),
                        escaparCsv(log.getEntidadAfectada()),
                        log.getIdEntidad().toString(),
                        log.getFechaAcceso().format(CSV_FECHA_FORMATO)));
            }
        }

        return salida.toByteArray();
    }

    // ---------- Helpers ----------

    private Specification<AuditoriaLogModel> construirFiltro(String correoUsuario, LocalDate desde, LocalDate hasta,
            AuditoriaEnum accion) {

        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();

            if (correoUsuario != null && !correoUsuario.isBlank()) {
                List<UUID> idsCoincidentes = usuarioRepository.findAll().stream()
                        .filter(u -> u.getCorreoInstitucional() != null
                                && u.getCorreoInstitucional().toLowerCase().contains(correoUsuario.toLowerCase()))
                        .map(UsuarioModel::getIdusuario)
                        .toList();

                // Si no hay coincidencias, forzamos un resultado vacío en vez de traer todo.
                condiciones.add(root.get("idUsuario").in(idsCoincidentes.isEmpty() ? List.of(UUID.randomUUID()) : idsCoincidentes));
            }

            if (desde != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("fechaAcceso"), desde.atStartOfDay()));
            }

            if (hasta != null) {
                LocalDateTime finDelDia = hasta.plusDays(1).atStartOfDay();
                condiciones.add(cb.lessThan(root.get("fechaAcceso"), finDelDia));
            }

            if (accion != null) {
                condiciones.add(cb.equal(root.get("accion"), accion));
            }

            return cb.and(condiciones.toArray(new Predicate[0]));
        };
    }

    private Map<UUID, UsuarioModel> resolverUsuarios(List<AuditoriaLogModel> registros) {
        List<UUID> ids = registros.stream()
                .map(AuditoriaLogModel::getIdUsuario)
                .distinct()
                .toList();

        Map<UUID, UsuarioModel> mapa = new HashMap<>();
        for (UUID id : ids) {
            usuarioRepository.findById(id).ifPresent(u -> mapa.put(id, u));
        }
        return mapa;
    }

    private String escaparCsv(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replace("\"", "\"\"");
        return "\"" + limpio + "\"";
    }
}
