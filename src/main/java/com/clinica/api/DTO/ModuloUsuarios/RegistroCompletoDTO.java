package com.clinica.api.DTO.ModuloUsuarios;

import java.util.UUID;

import com.clinica.api.DTO.Size;
import com.clinica.api.Models.Enums.TurnoEnum;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistroCompletoDTO {
    // Datos Comunes de Persona
    @NotBlank(message = "Primer nombre requerido")
    private String primerNombre;
    private String segundoNombre;
    @NotBlank(message = "Primer apellido requerido")
    private String primerApellido;
    private String segundoApellido;
    @NotBlank(message = "DNI requerido")
    @Size(min = 13, max = 13, message = "El DNI debe poseer exactamente 13 dígitos")
    private String dni;
    private String telefono;

    // Datos de Cuenta de Usuario
    @NotBlank(message = "Correo institucional requerido")
    @Email(message = "Debe ser un correo válido")
    private String correoInstitucional;
    @NotBlank(message = "La contraseña es obligatoria")
    private String usuarioPassword;


    //@NotNull(message ="El rol es mandatorio")
    private UUID idRol;

    // Campos condicionales para el Perfil de Estudiante
    private UUID idCentro;
    private String noCuenta;
    private String carrera;
    private String alergias;

    // Campos condicionales para el Perfil de Empleado (Si aplica asignación externa)
    private UUID idCargo;
    private UUID idEspecialidad;
    private TurnoEnum turno; // El front-end enviará "MATUTINO", "VESPERTINO" o "NOCTURNO"
    private UUID idTipoSangre;//tipo de sangreas

}
