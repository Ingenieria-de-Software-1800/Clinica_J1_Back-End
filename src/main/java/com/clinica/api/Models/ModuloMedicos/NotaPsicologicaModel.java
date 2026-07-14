package com.clinica.api.Models.ModuloMedicos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.fasterxml.jackson.annotation.JsonIgnore;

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
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notas_psicologicas", schema = "expedientes")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotaPsicologicaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idnota")
    private UUID idNota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idexpediente", nullable = false)
    private ExpedienteModel expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idpsicologo", nullable = false)
    private MedicoModel psicologo;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "contenido", nullable = true, length = 300)
    private String contenido;

    @JsonIgnore
    @OneToMany(mappedBy = "nota", fetch = FetchType.LAZY)
    List<NotaCompartidaModel> notasCompartidas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcita", nullable = false)
    private CitaModel cita;
}
