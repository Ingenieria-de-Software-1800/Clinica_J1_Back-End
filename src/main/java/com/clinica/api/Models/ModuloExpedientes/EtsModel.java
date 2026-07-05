package com.clinica.api.Models.ModuloExpedientes;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ets", schema = "expedientes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EtsModel {

    @Id
    @Column(name = "idets")
    private UUID idEts;

    @Column(name = "nombre", length = 100)
    private String nombre;
}