package com.clinica.api.Config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserDetailServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    
    // ❌ Se eliminó "private UsuarioModel usuarioModel;" 
    // Los servicios NUNCA deben guardar estado (datos de un usuario) a nivel de clase.

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        
        UsuarioModel usuario = usuarioRepository.findByCorreoInstitucional(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con correo: " + correo));

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(usuario.getRol().getNombrerol()));


        boolean isActive = usuario.getActivo() != null ? usuario.getActivo() : false;

        return new User(
            usuario.getCorreoInstitucional(),
            usuario.getUsuariopassword(),
            isActive, // 1. enabled: ¡AQUÍ ESTÁ LA MAGIA DE TU HU!
            true,     // 2. accountNonExpired: (La cuenta no ha caducado)
            true,     // 3. credentialsNonExpired: (La contraseña no ha caducado)
            true,     // 4. accountNonLocked: (La cuenta no está bloqueada por intentos fallidos)
            authorities
        );
    }

}