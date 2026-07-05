package com.clinica.api.Services.ModuloLogin;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.clinica.api.Config.JwtUtil;
import com.clinica.api.DTO.ModuloLogin.AuthResponseDTO;
import com.clinica.api.DTO.ModuloLogin.LoginDTO;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService{

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public AuthResponseDTO autenticar(LoginDTO dto) {
        // 1. Verificar existencia del usuario
        UsuarioModel usuario = usuarioRepository.findByCorreoInstitucional(dto.getCorreoInstitucional())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas: El correo o la contraseña no coinciden."));

        // 2. Verificar correspondencia de la contraseña cifrada
        if (!passwordEncoder.matches(dto.getUsuarioPassword(), usuario.getUsuariopassword())) {
            throw new BadCredentialsException("Credenciales inválidas: El correo o la contraseña no coinciden.");
        }

        // 3. Generar el componente de sesión efímero (JWT)
        String token = jwtUtil.generarToken(usuario);

        // 4. Retornar el DTO de salida limpio
        return new AuthResponseDTO(
                token,
                "Bearer",
                usuario.getCorreoInstitucional(),
                usuario.getRol().getNombrerol()
        );
    }

}
