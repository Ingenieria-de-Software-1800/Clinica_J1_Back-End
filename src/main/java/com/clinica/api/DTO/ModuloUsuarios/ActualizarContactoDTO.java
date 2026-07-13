package com.clinica.api.DTO.ModuloUsuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActualizarContactoDTO {

    @Pattern(regexp = "^\\d{8}$", message = "El teléfono debe contener exactamente 8 dígitos")
    private String telefono;
 
    @Email(message = "Debe ser un correo electrónico con formato válido")
    private String correoInstitucional;
}
