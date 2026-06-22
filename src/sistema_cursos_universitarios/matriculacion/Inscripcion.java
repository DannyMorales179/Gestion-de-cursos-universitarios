package sistema_cursos_universitarios.matriculacion;

import sistema_cursos_universitarios.usuarios.Estudiante;
import sistema_cursos_universitarios.planificacion.Paralelo;
import java.util.Objects;

// El comprobante transaccional del periodo en curso.
public class Inscripcion {
    private Estudiante estudiante;
    private Paralelo paralelo;

    // Constructor
    public Inscripcion(Estudiante estudiante, Paralelo paralelo) {
        this.estudiante = estudiante;
        this.paralelo = paralelo;
    }

    // Getters y Setters
    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Paralelo getParalelo() {
        return paralelo;
    }

    public void setParalelo(Paralelo paralelo) {
        this.paralelo = paralelo;
    }

    // SObreescrituras
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Inscripcion that = (Inscripcion) obj;
        return Objects.equals(estudiante, that.estudiante) && 
               Objects.equals(paralelo, that.paralelo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(estudiante, paralelo);
    }

    @Override
    public String toString() {
        return String.format("Estudiante: %s | %s", estudiante.getNombre(), paralelo.toString());
    }
}