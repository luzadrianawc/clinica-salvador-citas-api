package com.clinicasalvador.citas.service;

import com.clinicasalvador.citas.exception.RecursoNoEncontradoException;
import com.clinicasalvador.citas.model.EstadoCita;
import com.clinicasalvador.citas.model.Medico;
import com.clinicasalvador.citas.repository.CitaRepository;
import com.clinicasalvador.citas.repository.HorarioRepository;
import com.clinicasalvador.citas.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final HorarioRepository horarioRepository;
    private final CitaRepository citaRepository;

    public Medico crear(Medico medico) {
        medico.setIdMedico(null);
        return medicoRepository.save(medico);
    }

    public List<Medico> listar() {
        return medicoRepository.findAll();
    }

    public Medico buscarPorId(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el médico con id " + id));
    }

    public Medico actualizar(Long id, Medico datos) {
        Medico existente = buscarPorId(id);
        existente.setNombre(datos.getNombre());
        existente.setEspecialidad(datos.getEspecialidad());
        return medicoRepository.save(existente);
    }

    public void eliminar(Long id) {
        Medico existente = buscarPorId(id);
        medicoRepository.delete(existente);
    }

    // RF4: médicos de una especialidad que tienen al menos un horario libre en la fecha
    public List<Medico> disponibles(String especialidad, LocalDate fecha) {
        return medicoRepository.findByEspecialidadIgnoreCase(especialidad).stream()
                .filter(medico -> horarioRepository
                        .findByMedicoIdMedicoAndFecha(medico.getIdMedico(), fecha).stream()
                        .anyMatch(horario -> !citaRepository
                                .existsByHorarioIdHorarioAndEstado(horario.getIdHorario(), EstadoCita.PROGRAMADA)))
                .toList();
    }
}