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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="empleados", schema="empleados")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@NoArgsConstructor
@AllArgsConstructor
public class EmpleadoModel {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "idempleado", updatable = false, nullable = false)
    private UUID idempleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idpersona", referencedColumnName = "idpersona")
    private PersonaModel persona;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idusuario", referencedColumnName = "idusuario")
    private UsuarioModel usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcargo", referencedColumnName = "idcargo")
    private CargoModel cargo;
    
}

/* 		idempleado UUID,
		idpersona UUID,
		idusuario UUID,
		idcargo UUID,
		CONSTRAINT pk_empleados PRIMARY KEY(idempleado),
		CONSTRAINT fk_empleados FOREIGN KEY(idcargo)
			REFERENCES empleados.cargos(idcargo),
		CONSTRAINT fk_empleados_personas FOREIGN KEY(idpersona)
			REFERENCES personas.personas(idpersona),
		CONSTRAINT fk_empleados_usuarios FOREIGN KEY(idusuario)
			REFERENCES usuarios.usuarios(idusuario)*/
