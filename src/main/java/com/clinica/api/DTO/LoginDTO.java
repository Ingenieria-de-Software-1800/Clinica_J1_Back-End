package com.clinica.api.DTO;

import lombok.Data;

@Data
public class LoginDTO {
    
    @NotBlank(message = "El correo institucional es obligatorio.")
    @Email(message = "El formato del correo no es válido.")
    private String correoInstitucional;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String usuarioPassword;
}
