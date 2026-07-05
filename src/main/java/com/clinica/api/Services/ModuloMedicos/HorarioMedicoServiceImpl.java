package com.clinica.api.Services.ModuloMedicos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.api.DTO.ModuloMedicos.HorarioBloqueDTO;
import com.clinica.api.Models.ModuloCitas.CitaModel;
import com.clinica.api.Models.ModuloMedicos.HorarioMedicoModel;
import com.clinica.api.Models.ModuloMedicos.MedicoModel;
import com.clinica.api.Repository.ModuloCitas.CitaRepository;
import com.clinica.api.Repository.ModuloMedicos.HorarioMedicoRepository;
import com.clinica.api.Repository.ModuloMedicos.MedicoRepository;
import com.clinica.api.Utils.ValidadorHorarios;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HorarioMedicoServiceImpl implements HorarioMedicoService {

    private final MedicoRepository medicoRepository;
    private final HorarioMedicoRepository horarioRepository;
    private final ValidadorHorarios validadorHorarios;
    private final CitaRepository citaRepository;

    @Override
    @Transactional
    public void configurarCuadricula(UUID idMedico, List<HorarioBloqueDTO> bloques) {
        
        //CARGA COMPLETA E INMEDIATA: Trae al médico y sus horarios de un solo golpe
        MedicoModel medico = medicoRepository.findByIdWithHorarios(idMedico)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado."));

        validadorHorarios.validarSolapamiento(bloques);

        if (medico.getHorarios() != null) {
            medico.getHorarios().clear(); // Ahora esto es 100% en memoria (0 queries extra)
        }

        List<HorarioMedicoModel> modelos = bloques.stream().map(dto -> {
            HorarioMedicoModel h = new HorarioMedicoModel();
            h.setMedico(medico);
            h.setDiaSemana(dto.getDiaSemana());
            h.setHoraInicio(dto.getHoraInicio());
            h.setHoraFin(dto.getHoraFin());
            return h;
        }).toList();

        medico.getHorarios().addAll(modelos);
        medicoRepository.save(medico);
    }

@Override
    @Transactional(readOnly = true)
    public List<HorarioBloqueDTO> obtenerDisponibilidad(UUID idMedico, LocalDate fechaObjetivo) {
        
        // 1. Extraemos el día de la semana (1 = Lunes, ..., 7 = Domingo)
        // Esto coincide perfectamente con el CHECK(dia_semana BETWEEN 1 AND 7) de tu base de datos
        int diaSemana = fechaObjetivo.getDayOfWeek().getValue();

        // 2. Buscamos la plantilla base de trabajo de ese médico para ese día
        List<HorarioMedicoModel> bloquesConfigurados = horarioRepository
                .findByMedico_IdmedicoAndDiaSemana(idMedico, diaSemana);

        // Si el médico no trabaja ese día, retornamos una lista vacía inmediatamente
        if (bloquesConfigurados.isEmpty()) {
            return new ArrayList<>();
        }

        // Mapeamos los modelos a DTOs para manipularlos en memoria
        List<HorarioBloqueDTO> disponibilidad = new ArrayList<>();
        for (HorarioMedicoModel h : bloquesConfigurados) {
            HorarioBloqueDTO dto = new HorarioBloqueDTO();
            dto.setDiaSemana(h.getDiaSemana());
            dto.setHoraInicio(h.getHoraInicio());
            dto.setHoraFin(h.getHoraFin());
            disponibilidad.add(dto);
        }

        // 3. Buscamos TODAS las citas agendadas para ese médico en esa fecha específica
        List<CitaModel> citasDelDia = citaRepository.findByMedico_IdmedicoAndFecha(idMedico, fechaObjetivo);

        // 4. Restamos matemáticamente los horarios ocupados
        for (CitaModel cita : citasDelDia) {
            // Asumiendo que tu CitaModel tiene horaInicio y horaFin.
            // Si tu sistema usa duración fija (ej. 30 min), sería: cita.getHoraInicio().plusMinutes(30)
            LocalTime inicioCita = cita.getHorainicio(); 
            LocalTime finCita = cita.getHorafin(); 
            
            disponibilidad = restarIntervaloOcupado(disponibilidad, inicioCita, finCita);
        }

        return disponibilidad;
    }

    /**
     * Lógica de Aritmética de Intervalos
     * Este método privado divide los bloques de tiempo libres cuando una cita se sobrepone.
     * Ejemplo: Si hay un bloque de 08:00 a 12:00, y una cita de 09:00 a 10:00,
     * retorna dos bloques libres: [08:00 a 09:00] y [10:00 a 12:00].
     */
    private List<HorarioBloqueDTO> restarIntervaloOcupado(List<HorarioBloqueDTO> bloquesLibres, LocalTime inicioOcupado, LocalTime finOcupado) {
        List<HorarioBloqueDTO> bloquesResultantes = new ArrayList<>();

        for (HorarioBloqueDTO bloque : bloquesLibres) {
            
            // Condición A: La cita NO choca con este bloque libre (pasa por alto)
            if (finOcupado.compareTo(bloque.getHoraInicio()) <= 0 || inicioOcupado.compareTo(bloque.getHoraFin()) >= 0) {
                bloquesResultantes.add(bloque);
            } 
            // Condición B: Hay choque, debemos recortar o dividir el bloque
            else {
                // Generar fragmento libre ANTES de la cita (si hay espacio)
                if (bloque.getHoraInicio().isBefore(inicioOcupado)) {
                    HorarioBloqueDTO fragmento1 = new HorarioBloqueDTO();
                    fragmento1.setDiaSemana(bloque.getDiaSemana());
                    fragmento1.setHoraInicio(bloque.getHoraInicio());
                    fragmento1.setHoraFin(inicioOcupado);
                    bloquesResultantes.add(fragmento1);
                }
                
                // Generar fragmento libre DESPUÉS de la cita (si hay espacio)
                if (bloque.getHoraFin().isAfter(finOcupado)) {
                    HorarioBloqueDTO fragmento2 = new HorarioBloqueDTO();
                    fragmento2.setDiaSemana(bloque.getDiaSemana());
                    fragmento2.setHoraInicio(finOcupado);
                    fragmento2.setHoraFin(bloque.getHoraFin());
                    bloquesResultantes.add(fragmento2);
                }
            }
        }
        return bloquesResultantes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioBloqueDTO> obtenerCuadricula(UUID idMedico) {
        
        List<HorarioMedicoModel> horarios = horarioRepository.findByMedico_Idmedico(idMedico);
        
        return horarios.stream().map(h -> {
            HorarioBloqueDTO dto = new HorarioBloqueDTO();
            dto.setDiaSemana(h.getDiaSemana());
            dto.setHoraInicio(h.getHoraInicio());
            dto.setHoraFin(h.getHoraFin());
            return dto;
        }).toList();

    }
}