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

@Entity
@Table(name = "especialidades", schema = "empleados")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class EspecialidadModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idespecialidad", updatable = false, nullable = false)
    private UUID idespecialidad;

    @Column(name = "nombreespecialidad", length = 50, nullable = false)
    private String nombreespecialidad;

}
