package com.clinica.api.Models.ModuloExpedientes;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "estudiantes_informacion", schema = "expedientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudianteInformacionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idestudianteinformacion", updatable = false, nullable = false)
    private UUID idEstudianteInformacion;

    // Relación con EstudiantesModel
    @JsonBackReference
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idestudiante", referencedColumnName = "idestudiante", nullable = false)
    private EstudiantesModel estudiante;

    @Column(name = "estatura", precision = 4, scale = 2)
    private BigDecimal estatura;

    @Column(name = "peso", precision = 5, scale = 2)
    private BigDecimal peso;

    // Se mapea como UUID temporalmente para evitar dependencias de tablas faltantes
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idets") // Columna en la tabla estudiante_informacion
    private EtsModel ets;

    @Column(name = "diabetes")
    private Boolean diabetes;
}