package com.clinica.api.DTO.ModuloLogin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponseDTO {
    private String token;
    private String tipo;
    private String correoInstitucional;
    private String rol;

}
//AGREGAR EL NOMBREUSUARIO, 