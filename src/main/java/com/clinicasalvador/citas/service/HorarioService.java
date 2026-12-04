package com.clinicasalvador.citas.service;

import com.clinicasalvador.citas.dto.HorarioRequest;
import com.clinicasalvador.citas.exception.ConflictoException;
import com.clinicasalvador.citas.exception.ReglaNegocioException;
import com.clinicasalvador.citas.model.EstadoCita;
import com.clinicasalvador.citas.model.Horario;
import com.clinicasalvador.citas.model.Medico;
import com.clinicasalvador.citas.repository.CitaRepository;
import com.clinicasalvador.citas.repository.HorarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final CitaRepository citaRepository;
    private final MedicoService medicoService;

    public Horario crear(HorarioRequest request) {
        Medico medico = medicoService.buscarPorId(request.idMedico());

        if (LocalDateTime.of(request.fecha(), request.hora()).isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede crear un horario en una fecha u hora pasada");
        }

        boolean yaExiste = horarioRepository
                .findByMedicoIdMedicoAndFecha(medico.getIdMedico(), request.fecha()).stream()
                .anyMatch(h -> h.getHora().equals(request.hora()));
        if (yaExiste) {
            throw new ConflictoException("El médico ya tiene un horario a esa fecha y hora");
        }

        Horario horario = new Horario();
        horario.setMedico(medico);
        horario.setFecha(request.fecha());
        horario.setHora(request.hora());
        return horarioRepository.save(horario);
    }

    // RF5: horarios de un médico en una fecha que todavía no tienen cita programada
    public List<Horario> listarLibres(Long idMedico, LocalDate fecha) {
        medicoService.buscarPorId(idMedico);
        return horarioRepository.findByMedicoIdMedicoAndFecha(idMedico, fecha).stream()
                .filter(h -> !citaRepository
                        .existsByHorarioIdHorarioAndEstado(h.getIdHorario(), EstadoCita.PROGRAMADA))
                .toList();
    }
}