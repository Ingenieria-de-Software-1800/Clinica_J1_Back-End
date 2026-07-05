package com.clinica.api.Models.ModuloMedicos;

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
@Table(name = "notas_compartidas", schema = "expedientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotaCompartidaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idcompartida")
    private UUID idCompartida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idnota", nullable = false)
    private NotaPsicologicaModel nota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idmedico_destino", nullable = false)
    private MedicoModel medicoDestino;
}