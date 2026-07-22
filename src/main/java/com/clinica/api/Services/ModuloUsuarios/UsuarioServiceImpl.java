package com.clinica.api.Services.ModuloUsuarios;

import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloUsuarios.ActualizarContactoDTO;
import com.clinica.api.DTO.ModuloUsuarios.RegistroCompletoDTO;
import com.clinica.api.Exceptions.ResourceNotFoundException;
import com.clinica.api.Models.ModuloExpedientes.CentroModel;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloUsuarios.CargoModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.PersonaModel;
import com.clinica.api.Models.ModuloUsuarios.RolModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloExpedientes.CentroRepository;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloLogin.RolRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;
import com.clinica.api.Repository.ModuloUsuarios.CargoRepository;
import com.clinica.api.Repository.ModuloUsuarios.EmpleadoRepository;
import com.clinica.api.Repository.ModuloUsuarios.PersonaRepository;
import com.clinica.api.Services.ModuloExpedientes.ExpedienteService;
import com.clinica.api.Services.ModuloMedicos.MedicoService;

import jakarta.persistence.EntityNotFoundException;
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

    
    private final MedicoService medicoService;
    
    // MODIFICACIÓN 1: Inyección del micro-dominio de expedientes
    private final ExpedienteService expedienteService; 

    @Override
    @Transactional
    public UsuarioModel RegistrarPerfilCompleto(RegistroCompletoDTO dto, String rolOperador) {
        
        // 1. BUSCAR EL ROL DESTINO
        RolModel rolDestino = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> new IllegalArgumentException("El rol seleccionado no existe en el sistema."));

        String nombreRolDestino = rolDestino.getNombrerol().toUpperCase();

        // 2. VALIDACIÓN DE PERMISOS
        if (rolOperador.equals("RECEPCIONISTA")) {
            if (!nombreRolDestino.equals("ESTUDIANTES")) {
                throw new org.springframework.security.access.AccessDeniedException("Operación denegada: El personal de recepción solo puede registrar Estudiantes.");
            }
        } else if (!rolOperador.equals("ADMINISTRADOR")) {
            throw new org.springframework.security.access.AccessDeniedException("Operación denegada: Sus credenciales no poseen permisos de creación.");
        }

        // 2. VALIDACIÓN DE NO DUPLICIDAD (Se mantiene igual)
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
            
            // MODIFICACIÓN 2: Guardamos al estudiante y orquestamos la creación de su expediente
            EstudiantesModel estudianteGuardado = estudianteRepository.saveAndFlush(estudiante);

            com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO expDto = new com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO();
            expDto.setIdEstudiante(estudianteGuardado.getIdestudiante());
            expDto.setIdTipoSangre(dto.getIdTipoSangre());// Puede ir nulo, el ExpedienteService ya está listo para tolerarlo
            expDto.setAlergias(dto.getAlergias()); //MODIFICACION SOLICITADA PARA QUE SE RECIBAN ALERGIAS
            
            expedienteService.registrarExpediente(expDto);

        } else {
            // Manejo de perfiles de trabajo: Medicos, Recepcionista, Laboratorio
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
            
            // Guardamos el empleado y lo capturamos en una variable para pasarlo al MedicoService
            EmpleadoModel empleadoGuardado = empleadoRepository.save(empleado);

            // ====================================================================
            // INICIO LÓGICA AGREGADA: ORQUESTACIÓN DE REGISTRO CLÍNICO
            // ====================================================================
            if ("MEDICO".equalsIgnoreCase(cargo.getNombreCargo())) {
                
                // Validamos que el DTO incluya los datos de especialización
                if (dto.getIdEspecialidad() == null || dto.getTurno() == null) {
                    throw new IllegalArgumentException("Para registrar un Médico, es obligatorio seleccionar una Especialidad y un Turno.");
                }

                // Delegamos la creación al micro-dominio
                medicoService.registrarMedicoAsociado(empleadoGuardado, dto.getIdEspecialidad(), dto.getTurno());
            }
            // ====================================================================
            // FIN LÓGICA AGREGADA
            // ====================================================================
        }

        return usuario;
    }

    @Override
    public List<UsuarioModel> obtenerTodosLosUsuarios(){
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional
    public void alternarEstadoCuenta(UUID idUsuario) {
        
        UsuarioModel usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException("El usuario especificado no existe."));

        // Alternamos el estado actual (Si es true pasa a false, y viceversa)
        usuario.setActivo(!usuario.getActivo());

        usuarioRepository.save(usuario);
    }

    //update telefono y correo de estudiante

    @Override
    @Transactional
    public void actualizarContactoEstudiante(UUID idEstudiante, ActualizarContactoDTO dto) {

        boolean sinTelefono = dto.getTelefono() == null || dto.getTelefono().isBlank();
        boolean sinCorreo = dto.getCorreoInstitucional() == null || dto.getCorreoInstitucional().isBlank();

        if (sinTelefono && sinCorreo) {
            throw new IllegalArgumentException(
                    "Debe proporcionar al menos el teléfono o el correo electrónico a actualizar.");
        }

        EstudiantesModel estudiante = estudianteRepository.findById(idEstudiante)
                .orElseThrow(() -> new ResourceNotFoundException("El estudiante indicado no existe en el sistema."));

        // Teléfono: propiedad de PersonaModel, se persiste vía PersonaRepository
        if (!sinTelefono) {
            PersonaModel persona = estudiante.getPersona();
            persona.setTelefono(dto.getTelefono());
            personaRepository.save(persona);
        }

        // Correo institucional: propiedad de UsuarioModel, se persiste vía UsuarioRepository
        if (!sinCorreo) {
            UsuarioModel usuarioEstudiante = estudiante.getUsuario();

            usuarioRepository.findByCorreoInstitucional(dto.getCorreoInstitucional())
                    .filter(u -> !u.getIdusuario().equals(usuarioEstudiante.getIdusuario()))
                    .ifPresent(u -> {
                        throw new IllegalArgumentException(
                                "Conflicto: El correo institucional ya pertenece a otra cuenta.");
                    });

            usuarioEstudiante.setCorreoInstitucional(dto.getCorreoInstitucional());
            usuarioRepository.save(usuarioEstudiante);
        }
    }


}