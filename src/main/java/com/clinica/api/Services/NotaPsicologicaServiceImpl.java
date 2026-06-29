package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.CompartirNotaDTO;
import com.clinica.api.Models.EmpleadoModel;
import com.clinica.api.Models.MedicoModel;
import com.clinica.api.Models.NotaCompartidaModel;
import com.clinica.api.Models.NotaPsicologicaModel;
import com.clinica.api.Models.UsuarioModel;
import com.clinica.api.Repository.EmpleadoRepository;
import com.clinica.api.Repository.MedicoRepository;
import com.clinica.api.Repository.NotaCompartidaRepository;
import com.clinica.api.Repository.NotaPsicologicaRepository;
import com.clinica.api.Repository.UsuarioRepository;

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
}