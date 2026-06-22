package com.clinica.api.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
// Agregamos la restricción única requerida por la HU-08 para evitar choques de horario
@Table(name = "citas", schema = "expedientes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"fecha", "horainicio", "idmedico"})
})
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
    private LocalTime horainicio;

    @Column(name = "horafin", nullable = false)
    private LocalTime horafin;

    // CORRECCIÓN: Eliminamos el Enum y mapeamos a la tabla expedientes.estadocitas
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idestadocita", referencedColumnName = "idestadocita", nullable = false)
    private EstadoCitasModel estadoCita;

     @Column(name = "motivo_cancelacion", columnDefinition = "TEXT")
    private String motivoCancelacion;

    // null si la cita no ha sido cancelada
    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;

}