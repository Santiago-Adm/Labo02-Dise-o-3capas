package pe.edu.unsch.apiestudiantes.event;

import java.time.LocalDateTime;

public record MatriculaEvento(
        String tipoOperacion,
        Long matriculaId,
        String codigoUniversitario,
        String codigoCurso,
        String periodoAcademico,
        LocalDateTime fechaHora
) {
}
