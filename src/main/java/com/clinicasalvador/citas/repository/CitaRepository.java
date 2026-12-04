package com.clinicasalvador.citas.repository;

import com.clinicasalvador.citas.model.Cita;
import com.clinicasalvador.citas.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    boolean existsByHorarioIdHorarioAndEstado(Long idHorario, EstadoCita estado);

    List<Cita> findByPacienteIdPaciente(Long idPaciente);

    List<Cita> findByHorarioMedicoIdMedicoAndHorarioFecha(Long idMedico, java.time.LocalDate fecha);
}