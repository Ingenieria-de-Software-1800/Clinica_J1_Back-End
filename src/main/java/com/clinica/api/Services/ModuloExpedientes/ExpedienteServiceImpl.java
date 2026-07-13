package com.clinica.api.Services.ModuloExpedientes;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloExpedientes.ActualizarTipoSangreDTO;
import com.clinica.api.DTO.ModuloExpedientes.ExpedienteDTO;
import com.clinica.api.Models.ModuloExpedientes.EstudiantesModel;
import com.clinica.api.Models.ModuloExpedientes.ExpedienteModel;
import com.clinica.api.Repository.ModuloExpedientes.EstudianteRepository;
import com.clinica.api.Repository.ModuloExpedientes.ExpedienteRepository;
import com.clinica.api.Repository.ModuloExpedientes.TiposDeSangreRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpedienteServiceImpl implements ExpedienteService {

    private final ExpedienteRepository expedienteRepository;
    private final EstudianteRepository estudianteRepository;
    private final TiposDeSangreRepository tipoSangreRepository;

    @Override
    @Transactional
    public ExpedienteModel registrarExpediente(ExpedienteDTO dto) {
        
        // 1. Validar existencia del estudiante
        EstudiantesModel estudiante = estudianteRepository.findById(dto.getIdEstudiante())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró ningún estudiante con el ID proporcionado."));

        // 2. Evitar expedientes duplicados
        if (expedienteRepository.existsByEstudianteIdestudiante(estudiante.getIdestudiante())) {
            throw new IllegalStateException("Operación rechazada: El estudiante ya posee un expediente médico activo.");
        }

        // 3. Mapeo inicial
        ExpedienteModel nuevoExpediente = new ExpedienteModel();
        nuevoExpediente.setEstudiante(estudiante);
        nuevoExpediente.setAlergias(dto.getAlergias());

        // 4. LÓGICA MODIFICADA: Tolerancia a nulos. Solo busca el tipo de sangre si se envía.
        if (dto.getIdTipoSangre() != null) {
            var tipoSangre = tipoSangreRepository.findById(dto.getIdTipoSangre())
                    .orElseThrow(() -> new EntityNotFoundException("El tipo de sangre seleccionado no es válido."));
            nuevoExpediente.setTipoSangre(tipoSangre);
        }

        return expedienteRepository.save(nuevoExpediente);
    }

    @Override
    public ExpedienteModel buscarPorId(UUID idExpediente) {
        return expedienteRepository.findById(idExpediente)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el expediente indicado."));
    }

    @Override
    public ExpedienteModel buscarPorCuenta(String numeroCuenta) {
        return expedienteRepository.findByEstudianteNoCuenta(numeroCuenta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró ningún expediente médico asociado a esta cuenta."));
    }

    @Override
    public List<ExpedienteModel> buscarPorNombre(String terminoBusqueda) {
        List<ExpedienteModel> resultados = expedienteRepository
            .findByEstudiante_Persona_PrimerNombreContainingIgnoreCaseOrEstudiante_Persona_PrimerApellidoContainingIgnoreCase(terminoBusqueda, terminoBusqueda);
        
        if (resultados.isEmpty()) {
            throw new EntityNotFoundException("No se encontraron expedientes que coincidan con la búsqueda.");
        }
        return resultados;
    }

    @Override
    @Transactional
    public ExpedienteModel actualizarTipoSangre(UUID idExpediente, ActualizarTipoSangreDTO dto) {
        ExpedienteModel expediente = expedienteRepository.findById(idExpediente)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el expediente médico indicado."));

        var nuevoTipoSangre = tipoSangreRepository.findById(dto.getIdTipoSangre())
                .orElseThrow(() -> new EntityNotFoundException("El tipo de sangre seleccionado no existe en el catálogo."));

        expediente.setTipoSangre(nuevoTipoSangre);
        return expedienteRepository.save(expediente);
    }
}