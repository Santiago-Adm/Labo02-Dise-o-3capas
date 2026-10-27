package org.example.infrastructure.adapter.out.persistence;

import org.example.domain.model.estudiante;
import org.example.domain.repository.estudianteRepository;

import java.util.List;
import java.util.Optional;

public class estudianteRepositoryComposite implements estudianteRepository{
    private final estudianteRepository primario;    // PostgreSQL
    private final estudianteRepository secundario;  // JSON

    public estudianteRepositoryComposite(estudianteRepository primario, estudianteRepository secundario) {
        this.primario = primario;
        this.secundario = secundario;
    }

    @Override
    public void guardar(estudiante estudiante) {
        boolean guardadoEnPrimario = false;
        try {
            primario.guardar(estudiante);
            guardadoEnPrimario = true;
        } catch (Exception e) {
            System.err.println("[AVISO] Fallo en PostgreSQL al guardar: " + e.getMessage());
            System.err.println("[AVISO] Activando respaldo en JSON...");
        }

        // Siempre aseguramos el respaldo en JSON
        try {
            secundario.guardar(estudiante);
        } catch (Exception e) {
            if (!guardadoEnPrimario) {
                throw new IllegalStateException("Error crítico: No se pudo guardar ni en PostgreSQL ni en JSON.", e);
            }
        }
    }

    @Override
    public List<estudiante> listar() {
        try {
            return primario.listar();
        } catch (Exception e) {
            System.err.println("[AVISO] Fallo de conexión con PostgreSQL. Leyendo desde respaldo JSON...");
            return secundario.listar();
        }
    }

    @Override
    public void guardar(List<estudiante> estudiantes) {
        try {
            primario.guardar(estudiantes);
        } catch (Exception e) {
            System.err.println("[AVISO] Fallo al guardar lista en PostgreSQL. Usando JSON...");
        }
        secundario.guardar(estudiantes);
    }

    @Override
    public Optional<estudiante> buscarPorId(int id) {
        try {
            return primario.buscarPorId(id);
        } catch (Exception e) {
            System.err.println("[AVISO] Error al buscar en PostgreSQL. Consultando respaldo JSON...");
            return secundario.buscarPorId(id);
        }
    }

    @Override
    public boolean actualizar(estudiante estudiante) {
        boolean actPrimario = false;
        try {
            actPrimario = primario.actualizar(estudiante);
        } catch (Exception e) {
            System.err.println("[AVISO] Error al actualizar en PostgreSQL: " + e.getMessage());
        }

        boolean actSecundario = secundario.actualizar(estudiante);
        return actPrimario || actSecundario;
    }

    @Override
    public boolean eliminar(int id) {
        boolean elimPrimario = false;
        try {
            elimPrimario = primario.eliminar(id);
        } catch (Exception e) {
            System.err.println("[AVISO] Error al eliminar en PostgreSQL: " + e.getMessage());
        }

        boolean elimSecundario = secundario.eliminar(id);
        return elimPrimario || elimSecundario;
    }
}
