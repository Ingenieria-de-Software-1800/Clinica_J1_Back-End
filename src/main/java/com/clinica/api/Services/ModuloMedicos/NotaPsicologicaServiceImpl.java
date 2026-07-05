package com.clinica.api.Services.ModuloMedicos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloExpedientes.NotaPsicologicaDTO;
import com.clinica.api.DTO.ModuloMedicos.CompartirNotaDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Models.ModuloMedicos.NotaCompartidaModel;
import com.clinica.api.Models.ModuloMedicos.NotaPsicologicaModel;
import com.clinica.api.Models.ModuloUsuarios.EmpleadoModel;
import com.clinica.api.Models.ModuloUsuarios.UsuarioModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloExpedientes.NotaPsicologicaRepository;
import com.clinica.api.Repository.ModuloLogin.UsuarioRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Repository.ModuloMedicos.NotaCompartidaRepository;
import com.clinica.api.Repository.ModuloUsuarios.EmpleadoRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotaPsicologicaServiceImpl implements NotaPsicologicaService {

    private final NotaPsicologicaRepository notaPsicologicaRepository;
    private final NotaCompartidaRepository notaCompartidaRepository;
    private final MedicoRepository medicoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CitaRepository citaRepository;
    private final ExpedienteRepository expedienteRepository;

    @Override
    @Transactional(readOnly = true)
    public List<NotaPsicologicaModel> consultarNotasSeguras(UUID idExpediente, String correoOperador) {
        // 1. Identificar al usuario solicitante
        UsuarioModel usuario = usuarioRepository.findByCorreoInstitucional(correoOperador)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
                
        EmpleadoModel empleado = empleadoRepository.findByUsuario_Idusuario(usuario.getIdusuario())
                .orElseThrow(() -> new EntityNotFoundException("El usuario no es un empleado"));
                
        MedicoModel medico = medicoRepository.findByEmpleado_Usuario_Idusuario(empleado.getIdempleado())
                .orElseThrow(() -> new EntityNotFoundException("El empleado no está registrado como médico"));

        // 2. Regla de Negocio: Si su especialidad es Psicología, ve todo.
        if (medico.getEspecialidad().getNombreespecialidad().equalsIgnoreCase("Psicología")) {
            return notaPsicologicaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);
        }

        // 3. Regla de Privacidad: Si es otro médico, solo ve las compartidas explícitamente con él.
        return notaPsicologicaRepository.findByExpediente_IdexpedienteAndNotasCompartidas_MedicoDestino_IdmedicoOrderByFechaDesc(idExpediente, medico.getIdmedico());
    }

    @Override
    @Transactional
    public void compartirNotaManualmente(CompartirNotaDTO dto) {
        if (notaCompartidaRepository.existsByNota_IdNotaAndMedicoDestino_Idmedico(dto.getIdNota(), dto.getIdMedicoDestino())) {
            throw new IllegalStateException("Esta nota ya ha sido compartida con este médico");
        }

        NotaPsicologicaModel nota = notaPsicologicaRepository.findById(dto.getIdNota())
                .orElseThrow(() -> new EntityNotFoundException("Nota no encontrada"));
                
        MedicoModel medicoDestino = medicoRepository.findById(dto.getIdMedicoDestino())
                .orElseThrow(() -> new EntityNotFoundException("Médico destino no encontrado"));

        NotaCompartidaModel compartida = new NotaCompartidaModel();
        compartida.setNota(nota);
        compartida.setMedicoDestino(medicoDestino);
        notaCompartidaRepository.save(compartida);
    }

    @Override
    @Transactional
    public void registrarNota(NotaPsicologicaDTO dto, String correoOperador) {
        
        // 1. Validar la existencia de la cita
        CitaModel cita = citaRepository.findById(dto.getIdCita())
                .orElseThrow(() -> new IllegalArgumentException("La cita médica indicada no existe."));

        // 2. Validar la existencia del expediente
        ExpedienteModel expediente = expedienteRepository.findById(dto.getIdExpediente())
                .orElseThrow(() -> new IllegalArgumentException("El expediente indicado no existe."));

        // 3. Identificar al psicólogo usando el correo del token (Seguridad IDOR)
        UsuarioModel usuario = usuarioRepository.findByCorreoInstitucional(correoOperador)
                .orElseThrow(() -> new IllegalArgumentException("Usuario autenticado no encontrado en el sistema."));
        
        MedicoModel psicologoAutor = medicoRepository.findByEmpleado_Usuario_Idusuario(usuario.getIdusuario())
                .orElseThrow(() -> new IllegalArgumentException("El usuario autenticado no tiene un perfil de psicólogo asignado."));

        // 4. Construir y guardar la nota
        NotaPsicologicaModel nuevaNota = new NotaPsicologicaModel();
        nuevaNota.setCita(cita);
        nuevaNota.setExpediente(expediente);
        nuevaNota.setPsicologo(psicologoAutor); 
        nuevaNota.setContenido(dto.getContenido()); 
        nuevaNota.setFecha(LocalDateTime.now());

        notaPsicologicaRepository.save(nuevaNota);
    }
}