package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.RegistroCompletoDTO;
import com.clinica.api.Models.UsuarioModel;

public interface UsuarioService {

    UsuarioModel RegistrarPerfilCompleto(RegistroCompletoDTO dto, String rolOperador);
    List<UsuarioModel> obtenerTodosLosUsuarios();
    void alternarEstadoCuenta(UUID idUsuario);

}
