package com.clinica.api.Models.ModuloCitas;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idestadocita", referencedColumnName = "idestadocita", nullable = false)
    private EstadoCitasModel estadoCita;

    @Column(name= "motivocancelacion",length=300, nullable=false)
    private String motivocancelacion;

    @Column(name="es_seguimiento")
    private Boolean esSeguimiento = false;

    //HU-19-RELACION RECURSIVA: LA CITA PUEDE ORGANIZARSE DE UNA CONSULTA PREVIA
    //SE TRAE EL ID DESDE LA CONSULTA SE QUE SE ORGANIZO
    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name="id_consulta_origen")
    private ConsultaModel consultaOrigen;
}