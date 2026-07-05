package com.clinica.api.Repository.ModuloMedicos;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.clinica.api.Models.ModuloMedicos.HorarioMedicoModel;



@Repository
public interface HorarioMedicoRepository extends JpaRepository<HorarioMedicoModel, UUID>{

    void deleteByMedico_Idmedico(UUID idMedico);
    List<HorarioMedicoModel> findByMedico_IdmedicoAndDiaSemana(UUID idMedico, Integer diaSemana);

        List<HorarioMedicoModel> findByMedico_Idmedico(UUID idMedico);



}
