package com.clinica.api.DTO.ModuloAuditoria;

import java.time.LocalDateTime;
import java.util.UUID;

import com.clinica.api.Models.Enums.AuditoriaEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaLogResponseDTO {

    private UUID idLog;
    private UUID idUsuario;
    private String correoInstitucional;
    private String rol;
    private AuditoriaEnum accion;
    private String entidadAfectada;
    private UUID idEntidad;
    private LocalDateTime fechaAcceso;

}
