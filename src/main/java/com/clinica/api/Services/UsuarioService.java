package com.clinica.api.Services;

import com.clinica.api.DTO.RegistroCompletoDTO;
import com.clinica.api.Models.UsuarioModel;

public interface UsuarioService {

    UsuarioModel RegistrarPerfilCompleto(RegistroCompletoDTO dto, String rolOperador);
    

}
