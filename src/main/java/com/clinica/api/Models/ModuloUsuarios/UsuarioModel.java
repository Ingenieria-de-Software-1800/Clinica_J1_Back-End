package com.clinica.api.Models.ModuloUsuarios;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="usuarios", schema="usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})

public class UsuarioModel {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    @Column(name="idusuario", updatable=false, nullable=false)
    private UUID idusuario;

    @Column(name="correoinstitucional", length = 80, unique = true, nullable = false)
    private String correoInstitucional;


    @Column(name="usuariopassword", nullable=false,length = 80, unique = true)
    private String usuariopassword;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="idrol", referencedColumnName="idrol")
    private RolModel rol;
    

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}
