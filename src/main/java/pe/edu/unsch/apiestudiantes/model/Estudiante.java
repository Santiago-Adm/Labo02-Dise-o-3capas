package pe.edu.unsch.apiestudiantes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El código universitario es obligatorio")
    @Column(name = "codigo_universitario", unique = true, nullable = false, length = 15)
    private String codigoUniversitario;

    @NotBlank(message = "Los nombres son obligatorios")
    @Column(nullable = false, length = 100)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Column(nullable = false, length = 100)
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Column(unique = true, nullable = false, length = 120)
    private String correo;

    @NotBlank(message = "La carrera es obligatoria")
    @Column(nullable = false, length = 100)
    private String carrera;

    @NotNull(message = "El ciclo académico es obligatorio")
    @Min(value = 1, message = "El ciclo mínimo es 1")
    @Max(value = 12, message = "El ciclo máximo es 12")
    @Column(name = "ciclo_academico", nullable = false)
    private Integer cicloAcademico;

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "ACTIVO|INACTIVO", message = "El estado debe ser ACTIVO o INACTIVO")
    @Column(nullable = false, length = 10)
    private String estado = "ACTIVO";

    public Estudiante() {
    }

    public Estudiante(String codigoUniversitario, String nombres, String apellidos,
                      String correo, String carrera, Integer cicloAcademico, String estado) {
        this.codigoUniversitario = codigoUniversitario;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.carrera = carrera;
        this.cicloAcademico = cicloAcademico;
        this.estado = estado != null ? estado : "ACTIVO";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoUniversitario() { return codigoUniversitario; }
    public void setCodigoUniversitario(String codigoUniversitario) { this.codigoUniversitario = codigoUniversitario; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }

    public Integer getCicloAcademico() { return cicloAcademico; }
    public void setCicloAcademico(Integer cicloAcademico) { this.cicloAcademico = cicloAcademico; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}