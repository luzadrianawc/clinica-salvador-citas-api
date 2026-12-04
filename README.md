# Clínica Salvador - API de Citas

API REST para gestionar citas médicas: pacientes, médicos, horarios y citas (registrar, consultar, cancelar y reprogramar).

## Tecnologías
Java 21, Spring Boot, Spring Data JPA, PostgreSQL, JUnit 5 + Mockito, Docker.

## Cómo ejecutarlo
1. Instalar Docker Desktop.
2. En la carpeta del proyecto ejecutar: `docker compose up --build`
3. La API queda en http://localhost:8080

## Endpoints principales
| Método | Ruta | Descripción |
|---|---|---|
| POST | /api/pacientes | Registrar paciente |
| GET | /api/pacientes/{id} | Consultar paciente |
| POST | /api/medicos | Crear médico |
| GET | /api/medicos/disponibles | Médicos disponibles por especialidad y fecha |
| POST | /api/horarios | Crear horario |
| GET | /api/horarios/libres | Horarios libres de un médico |
| POST | /api/citas | Registrar cita |
| PATCH | /api/citas/{id}/cancelar | Cancelar cita |
| PUT | /api/citas/{id}/reprogramar | Reprogramar cita |
| GET | /api/citas/paciente/{id} | Citas de un paciente |

## Pruebas
`./mvnw test`

## Reglas de negocio clave
- Un horario no puede tener dos citas programadas (índice único en la base de datos).
- No se agenda en fechas u horas pasadas.
- Una cita cancelada no se puede reprogramar.
