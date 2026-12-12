package pe.edu.unsch.apiestudiantes.event;

import java.time.LocalDateTime;

public record EstudianteEvento(
        String tipoOperacion,
        Long estudianteId,
        String codigoUniversitario,
        String correo,
        LocalDateTime fechaHora
) {
}