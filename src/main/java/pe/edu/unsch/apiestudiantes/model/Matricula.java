package pe.edu.unsch.apiestudiantes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "matriculas",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_matricula_est_curso_periodo",
                columnNames = {"estudiante_id", "curso_id", "periodo_academico"}
        )
)
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El estudiante es obligatorio")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @NotNull(message = "El curso es obligatorio")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @NotBlank(message = "El periodo académico es obligatorio")
    @Column(name = "periodo_academico", nullable = false, length = 15)
    private String periodoAcademico;

    @NotBlank(message = "El estado de matrícula es obligatorio")
    @Pattern(regexp = "MATRICULADO|RETIRADO", message = "El estado debe ser MATRICULADO o RETIRADO")
    @Column(nullable = false, length = 15)
    private String estado = "MATRICULADO";

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    public Matricula() {
    }

    public Matricula(Estudiante estudiante, Curso curso, String periodoAcademico, String estado, LocalDateTime fechaRegistro) {
        this.estudiante = estudiante;
        this.curso = curso;
        this.periodoAcademico = periodoAcademico;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }

    public Curso getCurso() { return curso; }
    public void setCurso(Curso curso) { this.curso = curso; }

    public String getPeriodoAcademico() { return periodoAcademico; }
    public void setPeriodoAcademico(String periodoAcademico) { this.periodoAcademico = periodoAcademico; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
