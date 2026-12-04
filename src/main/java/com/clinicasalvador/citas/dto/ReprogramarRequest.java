package com.clinicasalvador.citas.dto;

import jakarta.validation.constraints.NotNull;

public record ReprogramarRequest(
        @NotNull(message = "El nuevo horario es obligatorio") Long idHorarioNuevo) {
}