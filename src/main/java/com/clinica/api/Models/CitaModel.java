package com.clinica.api.Models;

import java.time.LocalDate;
import java.time.LocalTime;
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
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "citas", schema = "expedientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idcita", updatable = false, nullable = false)
    private UUID idcita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idestudiante", referencedColumnName = "idestudiante", nullable = false)
    private EstudiantesModel estudiante;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idmedico", referencedColumnName = "idmedico", nullable = false)
    private MedicoModel medico;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "horainicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "horafin", nullable = false)
    private LocalTime horaFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_cita", length = 20, nullable = false)
    private EstadoCita  estadoCita = EstadoCita.AGENDADA;

    public enum EstadoCita {
        AGENDADA,
        CONFIRMADA,
        CANCELADA,
        ATENDIDA
    }



}
