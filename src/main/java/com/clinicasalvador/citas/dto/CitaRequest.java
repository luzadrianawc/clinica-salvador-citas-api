package com.clinicasalvador.citas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CitaRequest(
        @NotNull(message = "El paciente es obligatorio") Long idPaciente,
        @NotNull(message = "El horario es obligatorio") Long idHorario,
        @NotBlank(message = "El canal de origen es obligatorio") String canalOrigen,
        @NotBlank(message = "La EPS o convenio es obligatorio") String epsConvenio) {
}