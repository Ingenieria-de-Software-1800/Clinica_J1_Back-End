package com.clinica.api.Models.ModuloCitas;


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

@Entity
@Table(name = "estadocitas", schema = "expedientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoCitasModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idestadocita", updatable = false, nullable = false)
    private UUID idEstadoCita;

    @Column(name = "estado", length = 20)
    private String estado;
}
