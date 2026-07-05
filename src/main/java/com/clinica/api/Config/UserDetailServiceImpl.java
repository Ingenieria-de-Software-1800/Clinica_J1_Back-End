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
public class UserDetailServiceImpl implements UserDetailsService{

    private final UsuarioRepository usuarioRepository;
    private  UsuarioModel usuarioModel;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        UsuarioModel usuario = usuarioRepository.findByCorreoInstitucional(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con correo: " + correo));

        //String nombreRol = usuario.getRol().getNombrerol().toUpperCase();

        /*return new User(
                usuario.getCorreoInstitucional(),
                usuario.getUsuariopassword(),
                Collections.singletonList(new SimpleGrantedAuthority(nombreRol))
        );*/


        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(usuario.getRol().getNombrerol()));

        // Esto es lo que Spring Security compara contra el .hasAuthority() del SecurityConfig
        return new User(
            usuario.getCorreoInstitucional(),
            usuario.getUsuariopassword(),
            authorities
        );


    }

    public boolean isEnabled() {
        return usuarioModel.getActivo(); 
    }
}