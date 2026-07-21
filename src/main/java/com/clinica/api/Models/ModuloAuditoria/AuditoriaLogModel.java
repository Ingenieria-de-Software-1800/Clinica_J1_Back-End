package com.clinica.api.Models.ModuloAuditoria;

import java.time.LocalDateTime;
import java.util.UUID;

import com.clinica.api.Models.Enums.AuditoriaEnum;

import org.springframework.data.annotation.Immutable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "auditoria_log", schema = "auth")
@Immutable
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaLogModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log", updatable = false, nullable = false)
    private UUID idLog;

    @Column(name = "id_usuario", updatable = false, nullable = false)
    private UUID idUsuario;

    @Column(name = "rol", updatable = false, nullable = false)
    private String rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "accion", updatable = false, nullable = false, length = 50)
    private AuditoriaEnum accion;

    @Column(name = "entidad_afectada", updatable = false, nullable = false, length = 100)
    private String entidadAfectada;

    @Column(name = "id_entidad", updatable = false, nullable = false)
    private UUID idEntidad;

    @Column(name = "fecha_acceso", updatable = false, nullable = false)
    private LocalDateTime fechaAcceso;


}
