package pe.edu.unsch.apiestudiantes.event;

import java.time.LocalDateTime;

public record CursoEvento(
        String tipoOperacion,
        Long cursoId,
        String codigoCurso,
        String nombre,
        LocalDateTime fechaHora
) {
}