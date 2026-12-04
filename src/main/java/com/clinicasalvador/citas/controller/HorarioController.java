package com.clinicasalvador.citas.controller;

import com.clinicasalvador.citas.dto.HorarioRequest;
import com.clinicasalvador.citas.model.Horario;
import com.clinicasalvador.citas.service.HorarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final HorarioService horarioService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Horario crear(@Valid @RequestBody HorarioRequest request) {
        return horarioService.crear(request);
    }

    @GetMapping("/libres")
    public List<Horario> listarLibres(
            @RequestParam Long idMedico,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return horarioService.listarLibres(idMedico, fecha);
    }
}