package com.clinica.api.Models.ModuloMedicos;

import java.time.LocalDate;
import java.util.UUID;

import com.clinica.api.Models.ModuloUsuarios.UnidadModel;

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
@Table(name = "medicamentos", schema = "medicamentos")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class MedicamentoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idmedicamento", updatable = false, nullable = false)
    private UUID idMedicamento;

    @Column(name = "nombre", length = 150, nullable = false)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idunidad", referencedColumnName = "idunidad", nullable = true)
    private UnidadModel unidad;
    
    @Column(name = "fechavencimiento", nullable = true)
    private LocalDate fechaVencimiento;
}
