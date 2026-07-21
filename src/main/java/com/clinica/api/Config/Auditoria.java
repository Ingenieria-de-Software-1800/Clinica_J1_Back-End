package com.clinica.api.Config;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import com.clinica.api.Models.Enums.AuditoriaEnum;
import com.clinica.api.Models.ModuloAuditoria.AuditoriaLogModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloAuditoria.AuditoriaLogRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;

import lombok.RequiredArgsConstructor;

/**
 *  Rastreo Automático (Shadow Tracking).
 *
 * Intercepta silenciosamente cada petición exitosa hacia las rutas sensibles
 * (/api/expedientes/** y /api/consultas/**) y deja un registro inmutable de
 * quién accedió, con qué rol, a qué recurso y qué tipo de acción realizó.
 */
@Aspect
@Component
@RequiredArgsConstructor
public class Auditoria {

    private static final Logger logger = LoggerFactory.getLogger(Auditoria.class);

    private final AuditoriaLogRepository auditLogRepository;
    private final UsuarioRepository usuarioRepository;

    @Pointcut("execution(* com.clinica.api.Controller.ModuloExpedientes.ExpedienteController.*(..))")
    public void expedientesPointcut() {
    }

    @Pointcut("execution(* com.clinica.api.Controller.ModuloCitas.ConsultaController.*(..))")
    public void consultasPointcut() {
    }

    @AfterReturning(pointcut = "expedientesPointcut() || consultasPointcut()", returning = "resultado")
    public void registrarAcceso(JoinPoint joinPoint, Object resultado) {
        try {
            Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
            UUID idUsuario = extraerIdUsuarioAutenticado(autenticacion);
            if (idUsuario == null) {
                return; // No hay un usuario autenticado resuelto; nada que auditar.
            }

            AuditoriaEnum accion = deducirAccion(joinPoint);
            if (accion == null) {
                return; // Verbo HTTP no mapeado a una acción auditable conocida.
            }

            UUID idEntidad = deducirIdEntidad(joinPoint, resultado);
            if (idEntidad == null) {
                return; // No se pudo determinar sobre qué recurso puntual fue la operación
                        // (ej. una búsqueda que devuelve una lista); se omite en vez de
                        // inventar un identificador.
            }

            AuditoriaLogModel registro = new AuditoriaLogModel();
            registro.setIdUsuario(idUsuario);
            registro.setRol(extraerRol(autenticacion));
            registro.setAccion(accion);
            registro.setEntidadAfectada(deducirEntidadAfectada(joinPoint));
            registro.setIdEntidad(idEntidad);
            registro.setFechaAcceso(LocalDateTime.now());

            auditLogRepository.save(registro);

        } catch (Exception excepcionAuditoria) {
            // Fallar al auditar NUNCA debe tumbar la respuesta que ya recibió el usuario.
            logger.error("No se pudo registrar el log de auditoría para {}: {}",
                    joinPoint.getSignature(), excepcionAuditoria.getMessage(), excepcionAuditoria);
        }
    }

    // ---------- Helpers de extracción ----------

    private UUID extraerIdUsuarioAutenticado(Authentication autenticacion) {
        if (autenticacion == null || !autenticacion.isAuthenticated()
                || "anonymousUser".equals(autenticacion.getPrincipal())) {
            return null;
        }
        // El "username" del principal es el correo institucional (ver UserDetailServiceImpl)
        String correo = autenticacion.getName();
        return usuarioRepository.findByCorreoInstitucional(correo)
                .map(UsuarioModel::getIdusuario)
                .orElse(null);
    }

    private String extraerRol(Authentication autenticacion) {
        return autenticacion.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("DESCONOCIDO");
    }

    private AuditoriaEnum deducirAccion(JoinPoint joinPoint) {
        Method metodo = ((MethodSignature) joinPoint.getSignature()).getMethod();

        if (metodo.isAnnotationPresent(GetMapping.class)) {
            return AuditoriaEnum.LECTURA;
        }
        if (metodo.isAnnotationPresent(PostMapping.class)) {
            return AuditoriaEnum.CREACION;
        }
        if (metodo.isAnnotationPresent(PatchMapping.class) || metodo.isAnnotationPresent(PutMapping.class)) {
            return AuditoriaEnum.EDICION;
        }
        return null;
    }

    private String deducirEntidadAfectada(JoinPoint joinPoint) {
        String nombreControlador = joinPoint.getTarget().getClass().getSimpleName();
        return nombreControlador.endsWith("Controller")
                ? nombreControlador.substring(0, nombreControlador.length() - "Controller".length())
                : nombreControlador;
    }

   //
    private UUID deducirIdEntidad(JoinPoint joinPoint, Object resultado) {
        for (Object argumento : joinPoint.getArgs()) {
            if (argumento instanceof UUID uuid) {
                return uuid;
            }
        }

        Object cuerpo = resultado;
        if (resultado instanceof ResponseEntity<?> respuesta) {
            cuerpo = respuesta.getBody();
        }

        if (cuerpo == null) {
            return null;
        }

        if (cuerpo instanceof Map<?, ?> mapa) {
            for (Map.Entry<?, ?> entrada : mapa.entrySet()) {
                if (entrada.getValue() instanceof UUID uuid
                        && entrada.getKey() != null
                        && entrada.getKey().toString().toLowerCase().contains("id")) {
                    return uuid;
                }
            }
            return null;
        }

        for (Method metodoGetter : cuerpo.getClass().getMethods()) {
            boolean esGetterDeUuidSinArgumentos = metodoGetter.getName().startsWith("get")
                    && metodoGetter.getParameterCount() == 0
                    && metodoGetter.getReturnType().equals(UUID.class);

            if (esGetterDeUuidSinArgumentos) {
                try {
                    Object valor = metodoGetter.invoke(cuerpo);
                    if (valor instanceof UUID uuid) {
                        return uuid;
                    }
                } catch (ReflectiveOperationException ignorado) {
                    // Probamos con el siguiente getter candidato.
                }
            }
        }

        return null;
    }
}