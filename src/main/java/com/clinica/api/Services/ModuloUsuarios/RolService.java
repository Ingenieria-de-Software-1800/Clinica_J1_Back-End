package com.clinica.api.Services.ModuloUsuarios;

import java.util.List;

import com.clinica.api.Models.ModuloUsuarios.RolModel;

public interface RolService {
    List<RolModel> obtenerRolesPermitidos(String rolOperador);

}
