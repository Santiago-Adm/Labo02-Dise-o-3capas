package pe.edu.unsch.apiestudiantes.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.apiestudiantes.event.MatriculaEvento;
import pe.edu.unsch.apiestudiantes.exception.ResourceNotFoundException;
import pe.edu.unsch.apiestudiantes.model.Curso;
import pe.edu.unsch.apiestudiantes.model.Estudiante;
import pe.edu.unsch.apiestudiantes.model.Matricula;
import pe.edu.unsch.apiestudiantes.repository.CursoRepository;
import pe.edu.unsch.apiestudiantes.repository.EstudianteRepository;
import pe.edu.unsch.apiestudiantes.repository.MatriculaRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MatriculaService {

    private static final Logger log = LoggerFactory.getLogger(MatriculaService.class);
    private static final int MAX_CREDITOS_PERIODO = 22;

    private final MatriculaRepository matriculaRepository;
    private final EstudianteRepository estudianteRepository;
    private final CursoRepository cursoRepository;
    private final ApplicationEventPublisher eventPublisher;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            EstudianteRepository estudianteRepository,
            CursoRepository cursoRepository,
            ApplicationEventPublisher eventPublisher) {
        this.matriculaRepository = matriculaRepository;
        this.estudianteRepository = estudianteRepository;
        this.cursoRepository = cursoRepository;
        this.eventPublisher = eventPublisher;
    }

    public record MatriculaRequest(
            Long estudianteId,
            Long cursoId,
            String periodoAcademico
    ) {
    }

    @Transactional
    public Matricula registrar(MatriculaRequest request) {
        if (request.estudianteId() == null || request.cursoId() == null) {
            throw new IllegalArgumentException("Debe indicar estudianteId y cursoId válidos");
        }
        String periodo = request.periodoAcademico().trim();

        Estudiante estudiante = estudianteRepository.findById(request.estudianteId())
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado con ID: " + request.estudianteId()));

        if (!"ACTIVO".equalsIgnoreCase(estudiante.getEstado())) {
            throw new IllegalArgumentException("El estudiante no se encuentra ACTIVO para matricularse");
        }

        Curso curso = cursoRepository.findById(request.cursoId())
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con ID: " + request.cursoId()));

        if (matriculaRepository.existsByEstudianteIdAndCursoIdAndPeriodoAcademico(estudiante.getId(), curso.getId(), periodo)) {
            throw new IllegalArgumentException("El estudiante ya está matriculado en el curso en el periodo " + periodo);
        }

        List<Matricula> activasPeriodo = matriculaRepository
                .findByEstudianteIdAndPeriodoAcademicoAndEstado(estudiante.getId(), periodo, "MATRICULADO");

        int creditosActuales = activasPeriodo.stream()
                .mapToInt(m -> m.getCurso().getCreditos() != null ? m.getCurso().getCreditos() : 0)
                .sum();

        int creditosNuevos = curso.getCreditos() != null ? curso.getCreditos() : 0;
        if (creditosActuales + creditosNuevos > MAX_CREDITOS_PERIODO) {
            throw new IllegalArgumentException(
                    "Límite de créditos excedido para el periodo " + periodo + " (máximo " + MAX_CREDITOS_PERIODO + ")"
            );
        }

        log.debug("Registrando matrícula de estudiante {} en curso {} ({})", estudiante.getCodigoUniversitario(), curso.getCodigoCurso(), periodo);

        Matricula matricula = new Matricula(estudiante, curso, periodo, "MATRICULADO", LocalDateTime.now());
        Matricula guardada = matriculaRepository.save(matricula);

        eventPublisher.publishEvent(new MatriculaEvento(
                "MATRICULADO",
                guardada.getId(),
                estudiante.getCodigoUniversitario(),
                curso.getCodigoCurso(),
                periodo,
                LocalDateTime.now()
        ));

        return guardada;
    }

    public List<Matricula> listar() {
        return matriculaRepository.findAll();
    }

    public List<Matricula> listarPorEstudiante(Long estudianteId) {
        return matriculaRepository.findByEstudianteId(estudianteId);
    }

    @Transactional
    public Matricula retirar(Long id) {
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matrícula no encontrada con ID: " + id));
        matricula.setEstado("RETIRADO");
        Matricula actualizada = matriculaRepository.save(matricula);

        eventPublisher.publishEvent(new MatriculaEvento(
                "RETIRADO",
                actualizada.getId(),
                actualizada.getEstudiante().getCodigoUniversitario(),
                actualizada.getCurso().getCodigoCurso(),
                actualizada.getPeriodoAcademico(),
                LocalDateTime.now()
        ));

        return actualizada;
    }

    @Transactional
    public void eliminar(Long id) {
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matrícula no encontrada con ID: " + id));
        matriculaRepository.deleteById(id);

        eventPublisher.publishEvent(new MatriculaEvento(
                "ELIMINADO",
                matricula.getId(),
                matricula.getEstudiante().getCodigoUniversitario(),
                matricula.getCurso().getCodigoCurso(),
                matricula.getPeriodoAcademico(),
                LocalDateTime.now()
        ));
    }
}
