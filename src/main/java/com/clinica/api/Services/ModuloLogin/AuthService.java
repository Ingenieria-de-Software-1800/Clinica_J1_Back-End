package com.clinica.api.Services.ModuloLogin;

import com.clinica.api.DTO.ModuloLogin.AuthResponseDTO;
import com.clinica.api.DTO.ModuloLogin.LoginDTO;

public interface AuthService {
    AuthResponseDTO autenticar(LoginDTO dto);

}
