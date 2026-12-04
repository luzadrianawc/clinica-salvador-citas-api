package com.clinicasalvador.citas.service;

import com.clinicasalvador.citas.dto.CitaRequest;
import com.clinicasalvador.citas.exception.ConflictoException;
import com.clinicasalvador.citas.exception.RecursoNoEncontradoException;
import com.clinicasalvador.citas.exception.ReglaNegocioException;
import com.clinicasalvador.citas.model.Cita;
import com.clinicasalvador.citas.model.EstadoCita;
import com.clinicasalvador.citas.model.Horario;
import com.clinicasalvador.citas.model.Paciente;
import com.clinicasalvador.citas.repository.CitaRepository;
import com.clinicasalvador.citas.repository.HorarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CitaService {

    private final CitaRepository citaRepository;
    private final HorarioRepository horarioRepository;
    private final PacienteService pacienteService;
    private final MedicoService medicoService;

    @Transactional
    public Cita registrar(CitaRequest request) {
        Paciente paciente = pacienteService.buscarPorId(request.idPaciente());
        Horario horario = buscarHorario(request.idHorario());

        validarHorarioDisponible(horario);

        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setHorario(horario);
        cita.setEstado(EstadoCita.PROGRAMADA);
        cita.setCanalOrigen(request.canalOrigen());
        cita.setEpsConvenio(request.epsConvenio());
        return guardarProtegiendoConcurrencia(cita);
    }

    @Transactional
    public Cita cancelar(Long idCita) {
        Cita cita = buscarPorId(idCita);
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new ReglaNegocioException("La cita ya está cancelada");
        }
        cita.setEstado(EstadoCita.CANCELADA);
        return citaRepository.save(cita);
    }

    @Transactional
    public Cita reprogramar(Long idCita, Long idHorarioNuevo) {
        Cita cita = buscarPorId(idCita);

        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new ReglaNegocioException("Una cita cancelada no se puede reprogramar");
        }
        if (cita.getHorario().getIdHorario().equals(idHorarioNuevo)) {
            throw new ReglaNegocioException("El nuevo horario es el mismo de la cita actual");
        }

        Horario nuevo = buscarHorario(idHorarioNuevo);
        validarHorarioDisponible(nuevo);

        cita.setHorario(nuevo);
        return guardarProtegiendoConcurrencia(cita);
    }

    public Cita buscarPorId(Long idCita) {
        return citaRepository.findById(idCita)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la cita con id " + idCita));
    }

    public List<Cita> listarPorPaciente(Long idPaciente) {
        pacienteService.buscarPorId(idPaciente);
        return citaRepository.findByPacienteIdPaciente(idPaciente);
    }

    public List<Cita> listarPorMedicoYFecha(Long idMedico, LocalDate fecha) {
        medicoService.buscarPorId(idMedico);
        return citaRepository.findByHorarioMedicoIdMedicoAndHorarioFecha(idMedico, fecha);
    }

    private Horario buscarHorario(Long idHorario) {
        return horarioRepository.findById(idHorario)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el horario con id " + idHorario));
    }

    // RN4 (no pasado) y RN1 (no cruzar citas)
    private void validarHorarioDisponible(Horario horario) {
        if (LocalDateTime.of(horario.getFecha(), horario.getHora()).isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede agendar una cita en una fecha u hora pasada");
        }
        if (citaRepository.existsByHorarioIdHorarioAndEstado(horario.getIdHorario(), EstadoCita.PROGRAMADA)) {
            throw new ConflictoException("El horario ya está ocupado");
        }
    }

    // Si dos recepcionistas agendan a la vez, el índice único de la base de datos rechaza al segundo
    private Cita guardarProtegiendoConcurrencia(Cita cita) {
        try {
            return citaRepository.saveAndFlush(cita);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictoException("El horario ya fue ocupado por otro usuario");
        }
    }
}