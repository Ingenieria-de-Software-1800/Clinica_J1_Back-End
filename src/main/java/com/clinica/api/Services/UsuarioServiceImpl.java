package com.clinica.api.Services;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.RegistroCompletoDTO;
import com.clinica.api.Models.CargoModel;
import com.clinica.api.Models.CentroModel;
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.PersonaModel;
import com.clinica.api.Models.RolModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.CargoRepository;
import com.clinica.api.Repository.CentroRepository;
import com.clinica.api.Repository.EmpleadoRepository;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.PersonaRepository;
import com.clinica.api.Repository.RolRepository;
import com.clinica.api.Repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final CentroRepository centroRepository;
    private final CargoRepository cargoRepository;
    private final EstudianteRepository estudianteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioModel RegistrarPerfilCompleto(RegistroCompletoDTO dto) {
        
        // 1. CONTROL DE ACCESOS Y ROLES DE OPERACIÓN
        // Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // String rolOperador = auth.getAuthorities().iterator().next().getAuthority(); // Ej: "ROLE_RECEPCIONISTA"
            
        RolModel rolDestino = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> new IllegalArgumentException("El rol seleccionado no existe en el sistema."));

        String nombreRolDestino = rolDestino.getNombrerol().toUpperCase();

        // Aplicación estricta de la regla de negocio solicitada
        /*if (rolOperador.equals("ROLE_RECEPCIONISTA")) {
            if (!nombreRolDestino.equals("ESTUDIANTES")) {
                throw new AccessDeniedException("Operación denegada: El personal de recepción solo se encuentra autorizado para registrar cuentas de Estudiantes.");
            }
        } else if (!rolOperador.equals("ROLE_ADMINISTRADOR")) {
            throw new AccessDeniedException("Operación denegada: Sus credenciales no poseen permisos de creación de cuentas.");
        }*/

        // 2. VALIDACIÓN DE NO DUPLICIDAD
        if (personaRepository.findByDni(dto.getDni()).isPresent()) {
            throw new IllegalArgumentException("Conflicto: Una persona ya se encuentra registrada con el DNI proveído.");
        }
        if (usuarioRepository.findByCorreoInstitucional(dto.getCorreoInstitucional()).isPresent()) {
            throw new IllegalArgumentException("Conflicto: El correo institucional ya pertenece a una cuenta activa.");
        }

        // 3. PERSISTENCIA DE ENTIDAD MAESTRA (Persona)
        PersonaModel persona = new PersonaModel();
        persona.setPrimerNombre(dto.getPrimerNombre());
        persona.setSegundoNombre(dto.getSegundoNombre());
        persona.setPrimerApellido(dto.getPrimerApellido());
        persona.setSegundoApellido(dto.getSegundoApellido());
        persona.setDni(dto.getDni());
        persona.setTelefono(dto.getTelefono());
        persona = personaRepository.save(persona);

        // 4. PERSISTENCIA DE CREDENCIALES (Usuario)
        UsuarioModel usuario = new UsuarioModel();
        usuario.setCorreoInstitucional(dto.getCorreoInstitucional());
        usuario.setUsuariopassword(passwordEncoder.encode(dto.getUsuarioPassword()));
        usuario.setRol(rolDestino);
        usuario = usuarioRepository.save(usuario);

        // 5. BIFURCACIÓN DE LÓGICA DE ESPECIALIZACIÓN SEGÚN EL ROL DESTINO
        if (nombreRolDestino.equals("ESTUDIANTES")) {
            if (dto.getIdCentro() == null || dto.getNoCuenta() == null || dto.getCarrera() == null) {
                throw new IllegalArgumentException("Campos requeridos faltantes para el perfil de Estudiante.");
            }
            CentroModel centro = centroRepository.findById(dto.getIdCentro())
                    .orElseThrow(() -> new IllegalArgumentException("El centro universitario especificado no es válido."));

            EstudiantesModel estudiante = new EstudiantesModel();
            estudiante.setPersona(persona);
            estudiante.setUsuario(usuario);
            estudiante.setCentro(centro);
            estudiante.setNoCuenta(dto.getNoCuenta());
            estudiante.setCarrera(dto.getCarrera());
            estudianteRepository.save(estudiante);

        } else {
            // Manejo de perfiles de trabajo: Doctores, Recepcionista, Laboratorio
            EmpleadoModel empleado = new EmpleadoModel();
            empleado.setPersona(persona); 
            empleado.setUsuario(usuario);

            // Buscamos o asignamos el cargo de forma dinámica o mediante ID proveído
            CargoModel cargo;
            if (dto.getIdCargo() != null) {
                cargo = cargoRepository.findById(dto.getIdCargo())
                        .orElseThrow(() -> new IllegalArgumentException("El cargo especificado no existe."));
            } else {
                // Estrategia fallback: Intentar emparejar por el nombre del rol
                cargo = cargoRepository.findByNombreCargoIgnoreCase(nombreRolDestino)
                        .orElseThrow(() -> new IllegalArgumentException("No se detectó un ID de cargo válido ni equivalente automatizado para el rol: " + nombreRolDestino));
            }
            empleado.setCargo(cargo);
            empleadoRepository.save(empleado);
        }

        return usuario;
    }
}
