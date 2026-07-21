package com.clinica.api.Mappers.ModuloAuditoria;

import org.springframework.stereotype.Component;
import com.clinica.api.DTO.ModuloAuditoria.AuditoriaLogResponseDTO;
import com.clinica.api.Models.ModuloAuditoria.AuditoriaLogModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;

@Component
public class LogMapper {

    public AuditoriaLogResponseDTO toResponseDTO(AuditoriaLogModel log, UsuarioModel usuario) {
        return new AuditoriaLogResponseDTO(
                log.getIdLog(),
                log.getIdUsuario(),
                usuario != null ? usuario.getCorreoInstitucional() : "Usuario no disponible",
                log.getRol(),
                log.getAccion(),
                log.getEntidadAfectada(),
                log.getIdEntidad(),
                log.getFechaAcceso()
        );
    }
}
