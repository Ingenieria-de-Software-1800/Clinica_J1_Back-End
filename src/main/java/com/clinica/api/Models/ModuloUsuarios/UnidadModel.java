package com.clinica.api.Models.ModuloUsuarios;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@   Entity
@Table(name = "unidad", schema = "medicamentos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnidadModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idunidad", updatable = false, nullable = false)
    private UUID idUnidad;

    @Column(name = "unidad", nullable = false, length = 100)
    private String unidad;

}
