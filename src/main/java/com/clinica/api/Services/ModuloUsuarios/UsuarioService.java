package com.clinica.api.Services.ModuloUsuarios;

import java.util.List;
import java.util.UUID;

import com.clinica.api.DTO.ModuloUsuarios.ActualizarContactoDTO;
import com.clinica.api.DTO.ModuloUsuarios.RegistroCompletoDTO;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;

public interface UsuarioService {

    UsuarioModel RegistrarPerfilCompleto(RegistroCompletoDTO dto, String rolOperador);
    List<UsuarioModel> obtenerTodosLosUsuarios();
    void alternarEstadoCuenta(UUID idUsuario);

    void actualizarContactoEstudiante(UUID idEstudiante, ActualizarContactoDTO dto);
    

}
