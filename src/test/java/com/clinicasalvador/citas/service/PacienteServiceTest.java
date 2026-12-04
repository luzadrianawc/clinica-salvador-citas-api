package com.clinicasalvador.citas.service;

import com.clinicasalvador.citas.exception.ConflictoException;
import com.clinicasalvador.citas.model.Paciente;
import com.clinicasalvador.citas.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private PacienteService pacienteService;

    private Paciente paciente(String documento) {
        Paciente paciente = new Paciente();
        paciente.setDocumento(documento);
        paciente.setNombre("Paciente de prueba");
        return paciente;
    }

    @Test
    void registrar_conDocumentoNuevo_guardaElPaciente() {
        when(pacienteRepository.existsByDocumento("1001")).thenReturn(false);
        when(pacienteRepository.save(any(Paciente.class))).thenAnswer(inv -> inv.getArgument(0));

        Paciente resultado = pacienteService.registrar(paciente("1001"));

        assertEquals("1001", resultado.getDocumento());
        verify(pacienteRepository).save(any(Paciente.class));
    }

    @Test
    void registrar_conDocumentoRepetido_lanzaConflicto() {
        when(pacienteRepository.existsByDocumento("1001")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> pacienteService.registrar(paciente("1001")));
        verify(pacienteRepository, never()).save(any(Paciente.class));
    }
}