package com.clinicasalvador.citas.exception;

import java.time.LocalDateTime;

public record ErrorRespuesta(LocalDateTime fecha, int estado, String error, String mensaje) {
}