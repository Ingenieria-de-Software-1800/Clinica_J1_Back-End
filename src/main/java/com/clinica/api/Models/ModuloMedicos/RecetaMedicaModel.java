package com.clinica.api.Models.ModuloMedicos;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.clinica.api.Models.ModuloExpedientes.ConsultaModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;




@Entity
@Table(name = "recetasmedicas", schema = "medicamentos",
        uniqueConstraints = @UniqueConstraint(name = "uk_receta_consulta", columnNames = {"idconsulta"}))
@Data
@NoArgsConstructor
@AllArgsConstructor

public class RecetaMedicaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idreceta", updatable = false, nullable = false)
    private UUID idReceta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idmedico", referencedColumnName = "idmedico", nullable = false)
    private MedicoModel medico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idestudiante", referencedColumnName = "idestudiante", nullable = false)
    private EstudiantesModel estudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idconsulta", referencedColumnName = "idconsultas", nullable = false)
    private ConsultaModel consulta;


    @Column(name = "fechaemision", nullable = false)
    private LocalDate fechaEmision;

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<MedicamentoRecetaModel> detallesReceta;


}
