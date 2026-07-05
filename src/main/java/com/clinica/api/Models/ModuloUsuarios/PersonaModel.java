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
@Table(name = "personas", schema = "personas")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idpersona", updatable = false, nullable = false)
    private UUID idpersona;

    @Column(name = "primernombre", length = 30, nullable = false)
    private String primerNombre;

    @Column(name = "segundonombre", length = 30)
    private String segundoNombre;

    @Column(name = "primerapellido", length = 30, nullable = false)
    private String primerApellido;

    @Column(name = "segundoapellido", length = 30)
    private String segundoApellido;

    @Column(name = "dni", length = 13, unique = true, nullable = false)
    private String dni;

    @Column(name = "telefono", length = 8)
    private String telefono;

}
