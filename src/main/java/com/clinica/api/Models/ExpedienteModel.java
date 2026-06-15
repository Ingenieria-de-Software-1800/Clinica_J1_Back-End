package com.clinica.api.Models;

import jakarta.persistence.*;
import lombok.Data;
import java.util.UUID;

@Entity
@Table(name = "expedientes", schema = "expedientes")
@Data
public class ExpedienteModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID idexpediente;

    @OneToOne
    @JoinColumn(name = "idestudiante", nullable = false, unique = true)
    private EstudiantesModel estudiante;

    @ManyToOne
    @JoinColumn(name = "idtiposangre", nullable = false)
    private TiposDeSangreModel tipoSangre;

    @Column(columnDefinition = "TEXT")
    private String alergias;
}