package com.clinica.api.DTO.ModuloLogin;

import com.clinica.api.DTO.Email;
import com.clinica.api.DTO.NotBlank;

import lombok.Data;

@Data
public class LoginDTO {
    
    @NotBlank(message = "El correo institucional es obligatorio.")
    @Email(message = "El formato del correo no es válido.")
    private String correoInstitucional;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String usuarioPassword;
}
