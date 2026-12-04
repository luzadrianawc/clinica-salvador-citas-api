package com.clinicasalvador.citas.repository;

import com.clinicasalvador.citas.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HorarioRepository extends JpaRepository<Horario, Long> {

    List<Horario> findByMedicoIdMedicoAndFecha(Long idMedico, LocalDate fecha);
}