package com.clinica.api.Models.ModuloMedicos;

import java.math.BigDecimal;
import java.util.UUID;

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

@Entity
@Table(name = "medicamentosrecetas", schema = "medicamentos")
@Data
@AllArgsConstructor
@NoArgsConstructor



public class MedicamentoRecetaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idmedicamentoreceta", updatable = false, nullable = false)
    private UUID idMedicamentoReceta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idreceta", referencedColumnName = "idreceta", nullable = false)
    private RecetaMedicaModel receta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idmedicamento", referencedColumnName = "idmedicamento", nullable = false)
    private MedicamentoModel medicamento;

    @Column(name = "cantidad", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(name = "dosis", length = 200, nullable = false)
    private String dosis;
}
