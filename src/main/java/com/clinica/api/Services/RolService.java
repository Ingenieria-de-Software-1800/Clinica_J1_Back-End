package com.clinica.api.Services;

import java.util.List;

import com.clinica.api.Models.RolModel;

public interface RolService {
    List<RolModel> obtenerRolesPermitidos(String rolOperador);

}
