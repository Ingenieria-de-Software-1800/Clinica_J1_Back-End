package com.clinica.api.Services;

import java.beans.Transient;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.UsuarioRepository;

import jakarta.transaction.TransactionScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class UsuarioServiceAgg implements UsuarioService{
    //Inyeccion de dependecias
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioModel creaUsuarioModel(UsuarioModel usuario){
        //Verificar que el correo no este registrado
if (usuarioRepository.findByCorreoInstitucional(usuario.getCorreoinstucional()).isPresent()) {
            throw new IllegalArgumentException("El correo ya está registrado en el sistema.");
        }
        
        // Encriptar la contraseña antes de guardar en la base de datos
        usuario.setUsuariopassword(passwordEncoder.encode(usuario.getUsuariopassword()));
        
        return usuarioRepository.save(usuario);
    }
}
