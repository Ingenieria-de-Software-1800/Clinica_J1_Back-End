package com.clinica.api.Services;

import com.clinica.api.DTO.CompartirNotaDTO;
import com.clinica.api.Models.*;
import com.clinica.api.Repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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
                
        MedicoModel medico = medicoRepository.findByUsuario_Idusuario(empleado.getIdempleado())
                .orElseThrow(() -> new EntityNotFoundException("El empleado no está registrado como médico"));

        // 2. Regla de Negocio: Si su especialidad es Psicología, ve todo.
        if (medico.getEspecialidad().getNombreespecialidad().equalsIgnoreCase("Psicología")) {
            return notaPsicologicaRepository.findByExpediente_IdexpedienteOrderByFechaDesc(idExpediente);
        }

        // 3. Regla de Privacidad: Si es otro médico, solo ve las compartidas explícitamente con él.
        return notaPsicologicaRepository.findNotasCompartidasConMedico(idExpediente, medico.getIdmedico());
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