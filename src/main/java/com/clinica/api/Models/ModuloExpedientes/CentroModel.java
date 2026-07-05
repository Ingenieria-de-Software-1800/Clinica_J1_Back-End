package com.clinica.api.Models.ModuloExpedientes;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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
@Table(name="centros", schema="estudiantes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CentroModel {

    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    @Column(name="idcentro", nullable=false, updatable=false)
    private UUID idcentro;

    @Column(name="nombrecentro", length=60, nullable=false)
    private String nombrecentro;
    
}
