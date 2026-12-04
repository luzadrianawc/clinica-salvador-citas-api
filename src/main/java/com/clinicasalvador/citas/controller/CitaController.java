package com.clinicasalvador.citas.controller;

import com.clinicasalvador.citas.dto.CitaRequest;
import com.clinicasalvador.citas.dto.ReprogramarRequest;
import com.clinicasalvador.citas.model.Cita;
import com.clinicasalvador.citas.service.CitaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cita registrar(@Valid @RequestBody CitaRequest request) {
        return citaService.registrar(request);
    }

    @GetMapping("/{id}")
    public Cita buscarPorId(@PathVariable Long id) {
        return citaService.buscarPorId(id);
    }

    @PatchMapping("/{id}/cancelar")
    public Cita cancelar(@PathVariable Long id) {
        return citaService.cancelar(id);
    }

    @PutMapping("/{id}/reprogramar")
    public Cita reprogramar(@PathVariable Long id, @Valid @RequestBody ReprogramarRequest request) {
        return citaService.reprogramar(id, request.idHorarioNuevo());
    }

    @GetMapping("/paciente/{idPaciente}")
    public List<Cita> listarPorPaciente(@PathVariable Long idPaciente) {
        return citaService.listarPorPaciente(idPaciente);
    }

    @GetMapping("/medico/{idMedico}")
    public List<Cita> listarPorMedicoYFecha(
            @PathVariable Long idMedico,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return citaService.listarPorMedicoYFecha(idMedico, fecha);
    }
}