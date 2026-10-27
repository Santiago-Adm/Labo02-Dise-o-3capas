package org.example.infrastructure.adapter.out.persistence;

import org.example.domain.repository.cursoRepository;
import org.example.domain.repository.estudianteRepository;

public class repositoryFactory {
    private repositoryFactory() {
    }

    public static estudianteRepository crearEstudianteRepository() {
        // Obtenemos el adaptador primario (PostgreSQL) y el de respaldo (JSON)
        estudianteRepository postgresRepo = new estudianteRepositoryPostgres();
        estudianteRepository jsonRepo = new estudianteRepositoryJson();
        // Retornamos el repositorio compuesto con soporte dual y tolerancia a fallos
        return new estudianteRepositoryComposite(postgresRepo, jsonRepo);
    }

    public static cursoRepository crearCursoRepository() {
        // Obtenemos el adaptador primario (PostgreSQL) y el de respaldo (JSON)
        cursoRepository postgresRepo = new cursoRepositoryPostgres();
        cursoRepository jsonRepo = new cursoRepositoryJson();
        // Retornamos el repositorio compuesto con soporte dual y tolerancia a fallos
        return new cursoRepositoryComposite(postgresRepo, jsonRepo);
    }
}
