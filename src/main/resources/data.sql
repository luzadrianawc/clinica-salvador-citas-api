CREATE UNIQUE INDEX IF NOT EXISTS ux_cita_horario_programada
    ON cita (id_horario)
    WHERE estado = 'PROGRAMADA';