package com.clinica.api.Services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ActualizarTipoSangreDTO;
import com.clinica.api.DTO.ExpedienteDTO;
import com.clinica.api.Models.EstudiantesModel;
import com.clinica.api.Models.ExpedienteModel;
import com.clinica.api.Repository.EstudianteRepository;
import com.clinica.api.Repository.ExpedienteRepository;
import com.clinica.api.Repository.TiposDeSangreRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class ExpedienteServiceImpl implements ExpedienteService{

    private final ExpedienteRepository expedienteRepository;
    private final EstudianteRepository estudianteRepository;
    private final TiposDeSangreRepository tipoSangreRepository;

    @Override
    @Transactional
    public ExpedienteModel registrarExpediente(ExpedienteDTO dto) {
        
// 1. Validar existencia del estudiante directamente por su UUID
        EstudiantesModel estudiante = estudianteRepository.findById(dto.getIdEstudiante())
                .orElseThrow(() -> new EntityNotFoundException("No se encontró ningún estudiante con el ID proporcionado."));

        // 2. Aplicar regla de negocio: Evitar expedientes duplicados (1:1)
        if (expedienteRepository.existsByEstudianteIdestudiante(estudiante.getIdestudiante())) {
            throw new IllegalStateException("Operación rechazada: El estudiante ya posee un expediente médico activo.");
        }

        // 3. Validar tipo de sangre
        var tipoSangre = tipoSangreRepository.findById(dto.getIdTipoSangre())
                .orElseThrow(() -> new EntityNotFoundException("El tipo de sangre seleccionado no es válido."));

        // 4. Mapear y guardar
        ExpedienteModel nuevoExpediente = new ExpedienteModel();
        nuevoExpediente.setEstudiante(estudiante);
        nuevoExpediente.setTipoSangre(tipoSangre);
        nuevoExpediente.setAlergias(dto.getAlergias());

        return expedienteRepository.save(nuevoExpediente);
    }

    @Override
    public ExpedienteModel buscarPorCuenta(String numeroCuenta) {
        return expedienteRepository.findByEstudianteNoCuenta(numeroCuenta)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró ningún expediente médico asociado a esta cuenta."));
    }

    @Override
    public List<ExpedienteModel> buscarPorNombre(String terminoBusqueda) {
        
        // Pasamos el "terminoBusqueda" dos veces para que JPA lo aplique al Nombre OR al Apellido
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
        
        // 1. Buscar el expediente existente
        ExpedienteModel expediente = expedienteRepository.findById(idExpediente)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el expediente médico indicado."));

        // 2. Validar que el nuevo tipo de sangre exista en el catálogo
        var nuevoTipoSangre = tipoSangreRepository.findById(dto.getIdTipoSangre())
                .orElseThrow(() -> new EntityNotFoundException("El tipo de sangre seleccionado no existe en el catálogo."));

        // 3. Actualizar y guardar
        expediente.setTipoSangre(nuevoTipoSangre);
        
        return expedienteRepository.save(expediente);
    }

}
