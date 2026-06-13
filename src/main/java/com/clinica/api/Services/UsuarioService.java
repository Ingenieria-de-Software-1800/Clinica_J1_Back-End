package com.clinica.api.Services;

import com.clinica.api.Models.UsuarioModel;

public interface UsuarioService {

    UsuarioModel creaUsuarioModel(UsuarioModel usuario);

    UsuarioModel actualizarUsuario(UsuarioModel usuario);

}
