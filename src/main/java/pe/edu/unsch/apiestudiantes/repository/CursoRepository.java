package pe.edu.unsch.apiestudiantes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.apiestudiantes.model.Curso;

import java.util.List;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    List<Curso> findByCiclo(Integer ciclo);
}