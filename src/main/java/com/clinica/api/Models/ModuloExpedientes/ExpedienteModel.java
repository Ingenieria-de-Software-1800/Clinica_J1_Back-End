package com.clinica.api.Models.ModuloExpedientes;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "expedientes", schema = "expedientes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
@NoArgsConstructor
public class ExpedienteModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID idexpediente;

    @OneToOne
    @JoinColumn(name = "idestudiante", nullable = false, unique = true)
    private EstudiantesModel estudiante;

    @ManyToOne
    @JoinColumn(name = "idtiposangre", nullable = true)
    private TiposDeSangreModel tipoSangre;

    @Column(columnDefinition = "TEXT")
    private String alergias;
}