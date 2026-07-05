package com.clinica.api.Models.ModuloMedicos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.EspecialidadModel;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "medicos", schema = "empleados")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class MedicoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idmedico", updatable = false, nullable = false)
    private UUID idmedico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idespecialidad", referencedColumnName = "idespecialidad")
    private EspecialidadModel especialidad;
    @OneToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "idempleado", referencedColumnName = "idempleado")
    private EmpleadoModel empleado;

    /*@Column(name = "horainicio", nullable = false)
    private LocalTime horainicio;

    @Column(name = "horafin", nullable = false)
    private LocalTime horafin;

    @Enumerated(EnumType.STRING)
    @Column(name = "turno", length = 20, nullable = false)
        private TurnoEnum turno;*/

    @OneToMany(mappedBy = "medico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HorarioMedicoModel> horarios = new ArrayList<>();



}
