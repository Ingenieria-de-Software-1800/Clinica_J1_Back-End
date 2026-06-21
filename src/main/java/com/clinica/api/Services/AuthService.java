package com.clinica.api.Services;

import com.clinica.api.DTO.AuthResponseDTO;
import com.clinica.api.DTO.LoginDTO;

public interface AuthService {
    AuthResponseDTO autenticar(LoginDTO dto);

}
