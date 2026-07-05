package com.clinica.api.Models.ModuloUsuarios;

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
@Table(name = "roles", schema = "usuarios")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Data // Genera getters, setters, toString, equals y hashCode automáticamente
@NoArgsConstructor // Genera el constructor vacío requerido por JPA
@AllArgsConstructor // Genera un constructor con todos los argumentos
public class RolModel {

    @Id
    @Column(name = "idrol", updatable = false, nullable = false)
    private UUID idrol;

    @Column(name = "nombrerol", length = 50, nullable = false)
    private String nombrerol;
}