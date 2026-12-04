package com.clinicasalvador.citas.service;

import com.clinicasalvador.citas.exception.ConflictoException;
import com.clinicasalvador.citas.exception.RecursoNoEncontradoException;
import com.clinicasalvador.citas.model.Paciente;
import com.clinicasalvador.citas.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public Paciente registrar(Paciente paciente) {
        if (pacienteRepository.existsByDocumento(paciente.getDocumento())) {
            throw new ConflictoException("Ya existe un paciente con el documento " + paciente.getDocumento());
        }
        paciente.setIdPaciente(null);
        return pacienteRepository.save(paciente);
    }

    public List<Paciente> listar() {
        return pacienteRepository.findAll();
    }

    public Paciente buscarPorId(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el paciente con id " + id));
    }

    public Paciente buscarPorDocumento(String documento) {
        return pacienteRepository.findByDocumento(documento)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un paciente con el documento " + documento));
    }

    public Paciente actualizar(Long id, Paciente datos) {
        Paciente existente = buscarPorId(id);

        boolean cambioDocumento = !existente.getDocumento().equals(datos.getDocumento());
        if (cambioDocumento && pacienteRepository.existsByDocumento(datos.getDocumento())) {
            throw new ConflictoException("Ya existe un paciente con el documento " + datos.getDocumento());
        }

        existente.setDocumento(datos.getDocumento());
        existente.setNombre(datos.getNombre());
        existente.setTelefono(datos.getTelefono());
        existente.setCorreo(datos.getCorreo());
        existente.setAutorizaCorreo(datos.isAutorizaCorreo());
        existente.setAutorizaWhatsapp(datos.isAutorizaWhatsapp());
        existente.setAutorizaSms(datos.isAutorizaSms());
        return pacienteRepository.save(existente);
    }
}