package pe.edu.unsch.apiestudiantes.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import pe.edu.unsch.apiestudiantes.event.EstudianteEvento;
import pe.edu.unsch.apiestudiantes.exception.ResourceNotFoundException;
import pe.edu.unsch.apiestudiantes.model.Estudiante;
import pe.edu.unsch.apiestudiantes.repository.EstudianteRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EstudianteService {

    private static final Logger log = LoggerFactory.getLogger(EstudianteService.class);

    private final EstudianteRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public EstudianteService(EstudianteRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public Estudiante registrar(Estudiante estudiante) {
        log.debug("Registrando estudiante con código: {}", estudiante.getCodigoUniversitario());
        Estudiante guardado = repository.save(estudiante);
        eventPublisher.publishEvent(new EstudianteEvento(
                "REGISTRADO",
                guardado.getId(),
                guardado.getCodigoUniversitario(),
                guardado.getCorreo(),
                LocalDateTime.now()
        ));
        return guardado;
    }

    public List<Estudiante> listar() {
        return repository.findAll();
    }

    public Estudiante buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado con ID: " + id));
    }

    public List<Estudiante> buscarPorCarrera(String carrera) {
        return repository.findByCarreraIgnoreCase(carrera);
    }

    public Estudiante actualizar(Long id, Estudiante datos) {
        Estudiante estudiante = buscarPorId(id);
        estudiante.setCodigoUniversitario(datos.getCodigoUniversitario());
        estudiante.setNombres(datos.getNombres());
        estudiante.setApellidos(datos.getApellidos());
        estudiante.setCorreo(datos.getCorreo());
        estudiante.setCarrera(datos.getCarrera());
        estudiante.setCicloAcademico(datos.getCicloAcademico());
        estudiante.setEstado(datos.getEstado());

        Estudiante actualizado = repository.save(estudiante);
        eventPublisher.publishEvent(new EstudianteEvento(
                "ACTUALIZADO",
                actualizado.getId(),
                actualizado.getCodigoUniversitario(),
                actualizado.getCorreo(),
                LocalDateTime.now()
        ));
        return actualizado;
    }

    public void eliminar(Long id) {
        Estudiante estudiante = buscarPorId(id);
        repository.delete(estudiante);
        eventPublisher.publishEvent(new EstudianteEvento(
                "ELIMINADO",
                estudiante.getId(),
                estudiante.getCodigoUniversitario(),
                estudiante.getCorreo(),
                LocalDateTime.now()
        ));
    }
}