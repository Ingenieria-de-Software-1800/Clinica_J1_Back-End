package com.clinica.api.Services.ModuloLogin;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException; 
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

        // VALIDACIÓN (HU-36): Bloqueo de cuentas inactivas 
        // Se hace antes de validar la contraseña por seguridad
        if (usuario.getActivo() == null || !usuario.getActivo()) {
            throw new DisabledException("Tu cuenta ha sido desactivada. Contacta a un administrador.");
        }

        // 3. Verificar correspondencia de la contraseña cifrada
        if (!passwordEncoder.matches(dto.getUsuarioPassword(), usuario.getUsuariopassword())) {
            throw new BadCredentialsException("Credenciales inválidas: El correo o la contraseña no coinciden.");
        }

        // 4. Generar el componente de sesión efímero (JWT)
        String token = jwtUtil.generarToken(usuario);

        // 5. Retornar el DTO de salida limpio
        return new AuthResponseDTO(
                token,
                "Bearer",
                usuario.getCorreoInstitucional(),
                usuario.getRol().getNombrerol()
        );
    }
}
