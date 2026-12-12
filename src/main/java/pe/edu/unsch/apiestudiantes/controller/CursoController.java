package pe.edu.unsch.apiestudiantes.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unsch.apiestudiantes.model.Curso;
import pe.edu.unsch.apiestudiantes.service.CursoService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cursos")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Curso> registrar(@Valid @RequestBody Curso curso) {
        Curso nuevo = service.registrar(curso);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @GetMapping
    public ResponseEntity<List<Curso>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Curso> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/ciclo/{ciclo}")
    public ResponseEntity<List<Curso>> buscarPorCiclo(@PathVariable Integer ciclo) {
        return ResponseEntity.ok(service.buscarPorCiclo(ciclo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Curso> actualizar(@PathVariable Long id,
                                            @Valid @RequestBody Curso curso) {
        return ResponseEntity.ok(service.actualizar(id, curso));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}