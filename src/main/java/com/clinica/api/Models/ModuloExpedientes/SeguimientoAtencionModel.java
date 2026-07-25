package com.clinica.api.Models.ModuloExpedientes;

import java.time.LocalDate;
import java.util.UUID;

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


@Entity
@Table(name = "seguimiento_atencion", schema = "expedientes",uniqueConstraints = @UniqueConstraint(columnNames = {"id_consulta_origen"}))

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeguimientoAtencionModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_atencion", updatable = false, nullable = false)
    private UUID idAtencion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_consulta_origen", nullable = false)
    private ConsultaModel consultaOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_medico_atendio", nullable = false)
    private MedicoModel medicoAtendio;
 
    @Column(name = "fecha_atencion", nullable = false)
    private LocalDate fechaAtencion;
 
    @Column(name = "observacion", length = 300)
    private String observacion;
}
