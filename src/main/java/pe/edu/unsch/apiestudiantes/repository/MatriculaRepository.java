package pe.edu.unsch.apiestudiantes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.apiestudiantes.model.Matricula;

import java.util.List;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {
    List<Matricula> findByEstudianteId(Long estudianteId);
    List<Matricula> findByEstudianteIdAndPeriodoAcademicoAndEstado(Long estudianteId, String periodoAcademico, String estado);
    boolean existsByEstudianteIdAndCursoIdAndPeriodoAcademico(Long estudianteId, Long cursoId, String periodoAcademico);
}
