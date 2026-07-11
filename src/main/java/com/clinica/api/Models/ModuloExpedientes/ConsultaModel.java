package com.clinica.api.Models.ModuloExpedientes;

import java.time.LocalDate;
import java.util.UUID;

import com.clinica.api.Models.ModuloCitas.CitaModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
    @Column(name = "idconsultas")
    private UUID idConsultas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idexpediente", nullable = false)
    private ExpedienteModel expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcita", nullable = false)
    private CitaModel cita;

    @Column(name = "campo", length = 200)
    private String campo; // Funciona como el "área de atención"

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "diagnostico", columnDefinition = "TEXT")
    private String diagnostico;

    @Column(name="dias_reposo")
    private Integer diasReposo;

    @Column(name="require_seguimiento")
    private Boolean requireSeguimiento = false;

    @Column(name="fecha_seguimiento")
    private LocalDate fechaSeguimiento;

    @Column(name="estado_seguimiento")
    private String estadoSeguimiento = "NO_APLICA";

    /*public enum EstadoConsulta {
        EN_PROCESO,
        FINALIZADA
    }*/



}
