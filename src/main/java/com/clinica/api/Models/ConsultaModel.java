package com.clinica.api.Models;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa consulta medica
 */
@Entity
@Table(name = "consultas", schema = "expedientes")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class ConsultaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idconsulta", updatable = false, nullable = false)

    private UUID idconsulta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idestudiante", referencedColumnName = "idestudiante", nullable = false)
    private EstudiantesModel estudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idusuario", referencedColumnName = "idusuario", nullable = false)
    private UsuarioModel medico;

    @Column(name = "sintomas", columnDefinition = "TEXT")
    private String sintomas;

    @Column(name = "diagnostico", columnDefinition = "TEXT", nullable = false)
    private String diagnostico;

    @Column(name = "tratamiento", columnDefinition = "TEXT", nullable = false)
    private String tratamiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_consulta", length = 20, nullable = false)
    private EstadoConsulta estadoConsulta = EstadoConsulta.EN_PROCESO;
    
    @Column(name = "fecha_hora_consulta", nullable = false, updatable = false)
    private LocalDateTime fechaHoraConsulta;

    @PrePersist
    protected void asignarFechaHoraConsulta() {
        this.fechaHoraConsulta = LocalDateTime.now();
    }

    public enum EstadoConsulta {
        EN_PROCESO,
        FINALIZADA
    }



}
