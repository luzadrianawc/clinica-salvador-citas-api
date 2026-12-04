package com.clinicasalvador.citas.service;

import com.clinicasalvador.citas.dto.CitaRequest;
import com.clinicasalvador.citas.exception.ConflictoException;
import com.clinicasalvador.citas.exception.ReglaNegocioException;
import com.clinicasalvador.citas.model.Cita;
import com.clinicasalvador.citas.model.EstadoCita;
import com.clinicasalvador.citas.model.Horario;
import com.clinicasalvador.citas.model.Paciente;
import com.clinicasalvador.citas.repository.CitaRepository;
import com.clinicasalvador.citas.repository.HorarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private PacienteService pacienteService;

    @Mock
    private MedicoService medicoService;

    @InjectMocks
    private CitaService citaService;

    private Horario horario(Long id, LocalDate fecha) {
        Horario horario = new Horario();
        horario.setIdHorario(id);
        horario.setFecha(fecha);
        horario.setHora(LocalTime.of(9, 0));
        return horario;
    }

    private Paciente paciente() {
        Paciente paciente = new Paciente();
        paciente.setIdPaciente(1L);
        return paciente;
    }

    private Cita cita(EstadoCita estado, Horario horario) {
        Cita cita = new Cita();
        cita.setIdCita(1L);
        cita.setPaciente(paciente());
        cita.setHorario(horario);
        cita.setEstado(estado);
        return cita;
    }

    @Test
    void registrar_conHorarioLibre_creaCitaProgramada() {
        Horario horario = horario(1L, LocalDate.now().plusDays(5));
        when(pacienteService.buscarPorId(1L)).thenReturn(paciente());
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(citaRepository.existsByHorarioIdHorarioAndEstado(1L, EstadoCita.PROGRAMADA)).thenReturn(false);
        when(citaRepository.saveAndFlush(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.registrar(new CitaRequest(1L, 1L, "TELEFONICO", "Sura"));

        assertEquals(EstadoCita.PROGRAMADA, resultado.getEstado());
        assertEquals("TELEFONICO", resultado.getCanalOrigen());
        verify(citaRepository).saveAndFlush(any(Cita.class));
    }

    @Test
    void registrar_conHorarioOcupado_lanzaConflicto() {
        Horario horario = horario(1L, LocalDate.now().plusDays(5));
        when(pacienteService.buscarPorId(1L)).thenReturn(paciente());
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(citaRepository.existsByHorarioIdHorarioAndEstado(1L, EstadoCita.PROGRAMADA)).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> citaService.registrar(new CitaRequest(1L, 1L, "TELEFONICO", "Sura")));
    }

    @Test
    void registrar_conHorarioEnElPasado_lanzaReglaNegocio() {
        Horario horario = horario(1L, LocalDate.now().minusDays(1));
        when(pacienteService.buscarPorId(1L)).thenReturn(paciente());
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));

        assertThrows(ReglaNegocioException.class,
                () -> citaService.registrar(new CitaRequest(1L, 1L, "TELEFONICO", "Sura")));
    }

    @Test
    void registrar_conReservaSimultanea_lanzaConflicto() {
        Horario horario = horario(1L, LocalDate.now().plusDays(5));
        when(pacienteService.buscarPorId(1L)).thenReturn(paciente());
        when(horarioRepository.findById(1L)).thenReturn(Optional.of(horario));
        when(citaRepository.existsByHorarioIdHorarioAndEstado(1L, EstadoCita.PROGRAMADA)).thenReturn(false);
        when(citaRepository.saveAndFlush(any(Cita.class)))
                .thenThrow(new DataIntegrityViolationException("indice unico"));

        assertThrows(ConflictoException.class,
                () -> citaService.registrar(new CitaRequest(1L, 1L, "TELEFONICO", "Sura")));
    }

    @Test
    void cancelar_citaProgramada_cambiaEstadoACancelada() {
        Cita cita = cita(EstadoCita.PROGRAMADA, horario(1L, LocalDate.now().plusDays(5)));
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.cancelar(1L);

        assertEquals(EstadoCita.CANCELADA, resultado.getEstado());
    }

    @Test
    void cancelar_citaYaCancelada_lanzaReglaNegocio() {
        Cita cita = cita(EstadoCita.CANCELADA, horario(1L, LocalDate.now().plusDays(5)));
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));

        assertThrows(ReglaNegocioException.class, () -> citaService.cancelar(1L));
    }

    @Test
    void reprogramar_citaCancelada_lanzaReglaNegocio() {
        Cita cita = cita(EstadoCita.CANCELADA, horario(1L, LocalDate.now().plusDays(5)));
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));

        assertThrows(ReglaNegocioException.class, () -> citaService.reprogramar(1L, 2L));
    }

    @Test
    void reprogramar_conHorarioLibre_cambiaElHorario() {
        Cita cita = cita(EstadoCita.PROGRAMADA, horario(1L, LocalDate.now().plusDays(5)));
        Horario nuevo = horario(2L, LocalDate.now().plusDays(6));
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));
        when(horarioRepository.findById(2L)).thenReturn(Optional.of(nuevo));
        when(citaRepository.existsByHorarioIdHorarioAndEstado(2L, EstadoCita.PROGRAMADA)).thenReturn(false);
        when(citaRepository.saveAndFlush(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.reprogramar(1L, 2L);

        assertEquals(2L, resultado.getHorario().getIdHorario());
    }
}