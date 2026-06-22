package sistema_cursos_universitarios.evaluacion;

import sistema_cursos_universitarios.matriculacion.Inscripcion;
import java.util.Objects;

// Entidad que relaciona una inscripción activa con la calificación final obtenida por el estudiante.
public class Evaluacion implements Calificable {
    private Inscripcion inscripcion;
    private double notaFinal;

    // Constructor
    public Evaluacion(Inscripcion inscripcion, double notaFinal) throws EvaluacionException {
        this.inscripcion = inscripcion;
        setNotaFinal(notaFinal);
    }

    // Getters y Setters
    public Inscripcion getInscripcion() {
        return inscripcion;
    }

    public void setInscripcion(Inscripcion inscripcion) {
        this.inscripcion = inscripcion;
    }

    // Valida que la nota no sea menor a 0.0 ni mayor a 10.0 antes de asignarla.
    public void setNotaFinal(double notaFinal) throws EvaluacionException {
        if (notaFinal < NOTA_MINIMA || notaFinal > NOTA_MAXIMA) {
            throw new EvaluacionException("Regla de negocio: La nota final debe estar obligatoriamente en el rango de " 
                                          + NOTA_MINIMA + " a " + NOTA_MAXIMA + ".");
        }
        this.notaFinal = notaFinal;
    }

    // Sobreescrituras
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Evaluacion that = (Evaluacion) obj;
        // La unicidad de una evaluación está dada por la inscripción a la que pertenece
        return Objects.equals(inscripcion, that.inscripcion);
    }

    @Override
    public double getNotaFinal() {
        return notaFinal;
    }
    
    @Override
    public boolean isAprobado() {
        return this.notaFinal >= NOTA_MINIMA_APROBACION;
    }
        
    @Override
    public int hashCode() {
        return Objects.hash(inscripcion);
    }

    @Override
    public String toString() {
        String estado = isAprobado() ? "APROBADO" : "REPROBADO";
        return String.format("Estudiante: %s | Materia: %s | Paralelo: %d | Nota: %.2f | Estado: %s",
                inscripcion.getEstudiante().getNombre(),
                inscripcion.getParalelo().getMateria().getNombre(),
                inscripcion.getParalelo().getNumero(),
                notaFinal,
                estado);
    }
}