package org.example.infrastructure.adapter.out.persistence;

import org.example.domain.model.curso;
import org.example.domain.repository.cursoRepository;

import java.util.List;
import java.util.Optional;

public class cursoRepositoryComposite implements cursoRepository {

    private final cursoRepository primario;    // PostgreSQL
    private final cursoRepository secundario;  // JSON

    public cursoRepositoryComposite(cursoRepository primario, cursoRepository secundario) {
        this.primario = primario;
        this.secundario = secundario;
    }

    @Override
    public void guardar(curso curso) {
        boolean guardadoEnPrimario = false;
        try {
            primario.guardar(curso);
            guardadoEnPrimario = true;
        } catch (Exception e) {
            System.err.println("[AVISO] Fallo en PostgreSQL al guardar curso: " + e.getMessage());
            System.err.println("[AVISO] Activando respaldo en JSON...");
        }

        try {
            secundario.guardar(curso);
        } catch (Exception e) {
            if (!guardadoEnPrimario) {
                throw new IllegalStateException("Error crítico: No se pudo guardar el curso ni en PostgreSQL ni en JSON.", e);
            }
        }
    }

    @Override
    public List<curso> listar() {
        try {
            return primario.listar();
        } catch (Exception e) {
            System.err.println("[AVISO] Fallo de conexión con PostgreSQL. Leyendo cursos desde respaldo JSON...");
            return secundario.listar();
        }
    }

    @Override
    public void guardar(List<curso> cursos) {
        try {
            primario.guardar(cursos);
        } catch (Exception e) {
            System.err.println("[AVISO] Fallo al guardar lista de cursos en PostgreSQL. Usando JSON...");
        }
        secundario.guardar(cursos);
    }

    @Override
    public Optional<curso> buscarPorId(int id) {
        try {
            return primario.buscarPorId(id);
        } catch (Exception e) {
            System.err.println("[AVISO] Error al buscar curso en PostgreSQL. Consultando respaldo JSON...");
            return secundario.buscarPorId(id);
        }
    }

    @Override
    public boolean actualizar(curso curso) {
        boolean actPrimario = false;
        try {
            actPrimario = primario.actualizar(curso);
        } catch (Exception e) {
            System.err.println("[AVISO] Error al actualizar curso en PostgreSQL: " + e.getMessage());
        }

        boolean actSecundario = secundario.actualizar(curso);
        return actPrimario || actSecundario;
    }

    @Override
    public boolean eliminar(int id) {
        boolean elimPrimario = false;
        try {
            elimPrimario = primario.eliminar(id);
        } catch (Exception e) {
            System.err.println("[AVISO] Error al eliminar curso en PostgreSQL: " + e.getMessage());
        }

        boolean elimSecundario = secundario.eliminar(id);
        return elimPrimario || elimSecundario;
    }
}
