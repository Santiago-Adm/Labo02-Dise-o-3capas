package pe.edu.unsch.apiestudiantes.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import pe.edu.unsch.apiestudiantes.event.CursoEvento;
import pe.edu.unsch.apiestudiantes.exception.ResourceNotFoundException;
import pe.edu.unsch.apiestudiantes.model.Curso;
import pe.edu.unsch.apiestudiantes.repository.CursoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CursoService {

    private static final Logger log = LoggerFactory.getLogger(CursoService.class);

    private final CursoRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public CursoService(CursoRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public Curso registrar(Curso curso) {
        log.debug("Registrando curso con código: {}", curso.getCodigoCurso());
        Curso guardado = repository.save(curso);
        eventPublisher.publishEvent(new CursoEvento(
                "REGISTRADO",
                guardado.getId(),
                guardado.getCodigoCurso(),
                guardado.getNombre(),
                LocalDateTime.now()
        ));
        return guardado;
    }

    public List<Curso> listar() {
        return repository.findAll();
    }

    public Curso buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con ID: " + id));
    }

    public List<Curso> buscarPorCiclo(Integer ciclo) {
        return repository.findByCiclo(ciclo);
    }

    public Curso actualizar(Long id, Curso datos) {
        Curso curso = buscarPorId(id);
        curso.setCodigoCurso(datos.getCodigoCurso());
        curso.setNombre(datos.getNombre());
        curso.setCreditos(datos.getCreditos());
        curso.setCiclo(datos.getCiclo());

        Curso actualizado = repository.save(curso);
        eventPublisher.publishEvent(new CursoEvento(
                "ACTUALIZADO",
                actualizado.getId(),
                actualizado.getCodigoCurso(),
                actualizado.getNombre(),
                LocalDateTime.now()
        ));
        return actualizado;
    }

    public void eliminar(Long id) {
        Curso curso = buscarPorId(id);
        repository.delete(curso);
        eventPublisher.publishEvent(new CursoEvento(
                "ELIMINADO",
                curso.getId(),
                curso.getCodigoCurso(),
                curso.getNombre(),
                LocalDateTime.now()
        ));
    }
}