package com.clinica.api.Models;

import java.util.UUID;

import org.springframework.boot.autoconfigure.web.WebProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name= ="usuarios.roles")
public class RolModel extends Serializable {

    @Id
    private UUID idrol;
    @Id
    private String nombrerol;


    
}
