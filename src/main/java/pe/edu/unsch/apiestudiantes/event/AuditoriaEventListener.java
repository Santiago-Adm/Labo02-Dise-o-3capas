package pe.edu.unsch.apiestudiantes.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaEventListener.class);

    @EventListener
    public void manejarEventoEstudiante(EstudianteEvento evento) {
        log.info("[AUDITORIA-ESTUDIANTE] Operacion={} | ID={} | Codigo={} | Correo={} | Timestamp={}",
                evento.tipoOperacion(),
                evento.estudianteId(),
                evento.codigoUniversitario(),
                evento.correo(),
                evento.fechaHora());
    }

    @EventListener
    public void manejarEventoCurso(CursoEvento evento) {
        log.info("[AUDITORIA-CURSO] Operacion={} | ID={} | Codigo={} | Nombre={} | Timestamp={}",
                evento.tipoOperacion(),
                evento.cursoId(),
                evento.codigoCurso(),
                evento.nombre(),
                evento.fechaHora());
    }
}