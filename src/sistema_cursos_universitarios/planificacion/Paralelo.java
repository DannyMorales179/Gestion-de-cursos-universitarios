package sistema_cursos_universitarios.planificacion;

import sistema_cursos_universitarios.usuarios.Profesor;
import java.util.ArrayList;
import java.util.Objects;

public class Paralelo {
    private int numero;
    private Materia materia;
    private int cupoMaximo;
    private String aula;
    private ArrayList<Horario> horarios; // Ahora soporta múltiples días/bloques
    private Profesor profesorAsignado;

    // Constructor Completo
    public Paralelo(int numero, Materia materia, int cupoMaximo, String aula, ArrayList<Horario> horarios, Profesor profesorAsignado) {
        this.numero = numero;
        this.materia = materia;
        this.cupoMaximo = cupoMaximo;
        this.aula = aula;
        this.horarios = horarios;
        this.profesorAsignado = profesorAsignado;
    }

    // Constructor Sobrecargado (Sin profesor asignado)
    public Paralelo(int numero, Materia materia, int cupoMaximo, String aula, ArrayList<Horario> horarios) {
        this.numero = numero;
        this.materia = materia;
        this.cupoMaximo = cupoMaximo;
        this.aula = aula;
        this.horarios = horarios;
        this.profesorAsignado = null;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public Materia getMateria() {
        return materia;
    }

    public void setMateria(Materia materia) {
        this.materia = materia;
    }

    public int getCupoMaximo() {
        return cupoMaximo;
    }

    public void setCupoMaximo(int cupoMaximo) {
        this.cupoMaximo = cupoMaximo;
    }

    public String getAula() {
        return aula;
    }

    public void setAula(String aula) {
        this.aula = aula;
    }

    public ArrayList<Horario> getHorarios() {
        return horarios;
    }

    public void setHorarios(ArrayList<Horario> horarios) {
        this.horarios = horarios;
    }

    public Profesor getProfesorAsignado() {
        return profesorAsignado;
    }

    public void setProfesorAsignado(Profesor profesorAsignado) {
        this.profesorAsignado = profesorAsignado;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Paralelo paralelo = (Paralelo) obj;
        return numero == paralelo.numero && 
               Objects.equals(materia.getCodigo(), paralelo.materia.getCodigo());
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero, materia.getCodigo());
    }

    @Override
    public String toString() {
        String infoProfesor = (profesorAsignado != null) ? profesorAsignado.getNombre() : "Por asignar";
        
        // Formatear la lista de horarios para imprimirla limpiamente
        StringBuilder sbHorarios = new StringBuilder();
        for (Horario h : horarios) {
            sbHorarios.append("[").append(h.toString()).append("] ");
        }

        return String.format("Materia: %s | Paralelo: %d | Aula: %s | Horarios: %s| Cupo: %d | Profesor: %s",
                materia.getNombre(), numero, aula, sbHorarios.toString(), cupoMaximo, infoProfesor);
    }
}