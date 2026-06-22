package sistema_cursos_universitarios.matriculacion;

import sistema_cursos_universitarios.planificacion.Materia;
import sistema_cursos_universitarios.evaluacion.Calificable;

//Objeto valor inmutable que representa el desempeño de un alumno en una materia durante un término anterior.
public class RegistroAcademico implements Calificable {
    private Materia materia;
    private double notaFinal;

    // Constructor
    public RegistroAcademico(Materia materia, double notaFinal) {
        this.materia = materia;
        this.notaFinal = notaFinal;
    }

    // Getters y Setters
    public Materia getMateria() {
        return materia;
    }

    public void setMateria(Materia materia) {
        this.materia = materia;
    }

    public void setNotaFinal(double notaFinal) {
        this.notaFinal = notaFinal;
    }

    // Sobreescritura
    @Override
    public double getNotaFinal() {
        return notaFinal;
    }
    
    @Override
    public boolean isAprobado() {
        return this.notaFinal >= NOTA_MINIMA_APROBACION;
    }
    
    @Override
    public String toString() {
        String estado = isAprobado() ? "Aprobada" : "Reprobada";
        return String.format("Materia: %s | Nota: %.2f | Estado: %s", materia.getNombre(), notaFinal, estado);
    }
}