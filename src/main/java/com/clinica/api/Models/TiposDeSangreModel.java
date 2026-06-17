package com.clinica.api.Models;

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
@Table(name = "tiposdesangre", schema = "expedientes")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@NoArgsConstructor
@AllArgsConstructor
public class TiposDeSangreModel {

    @Id
    @Column(name = "idtiposangre", nullable = false, updatable = false)
    private UUID idTipoSangre;

    @Column(name = "tiposangre", length = 100, nullable = false)
    private String tipoSangre;


}
