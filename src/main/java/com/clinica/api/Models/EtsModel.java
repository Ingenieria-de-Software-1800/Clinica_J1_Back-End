package com.clinica.api.Models;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ets", schema = "expedientes")
@Data
@NoArgsConstructor
public class EtsModel {

    @Id
    @Column(name = "idets")
    private UUID idEts;

    @Column(name = "nombre", length = 100)
    private String nombre;
}