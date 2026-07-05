package com.clinica.api.Models.ModuloUsuarios;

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
@Table(name="cargos", schema="empleados")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@NoArgsConstructor
@AllArgsConstructor
public class CargoModel {

    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    @Column(name="idcargo", updatable=false, nullable=false)
    private UUID idcargo;

    @Column(name="nombrecargo", length=50, nullable= false)
    private String nombreCargo;
    
}
