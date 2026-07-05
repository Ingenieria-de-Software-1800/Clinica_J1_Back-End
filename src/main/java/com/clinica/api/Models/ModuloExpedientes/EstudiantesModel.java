package com.clinica.api.Models.ModuloExpedientes;

import java.util.UUID;

import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="estudiantes", schema="estudiantes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudiantesModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idestudiante", updatable = false, nullable = false)
    private UUID idestudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idpersona", referencedColumnName = "idpersona")
    private PersonaModel persona;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idusuario", referencedColumnName = "idusuario")
    private UsuarioModel usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcentro", referencedColumnName = "idcentro")
    private CentroModel centro;

    @Column(name = "nocuenta", length = 12, nullable = false)
    private String noCuenta;

    @Column(name = "carrera", length = 100, nullable = false)
    private String carrera;


    @JsonManagedReference
    @OneToOne(mappedBy = "estudiante", cascade = CascadeType.ALL, fetch = jakarta.persistence.FetchType.LAZY)
    private EstudianteInformacionModel estudianteInformacion;
    
}
/*		CAMPOS DE TABLA
        idestudiante UUID,
		idpersona UUID,
		idusuario UUID,
		idcentro UUID,
		nocuenta VARCHAR(12),
		carrera VARCHAR(100), */