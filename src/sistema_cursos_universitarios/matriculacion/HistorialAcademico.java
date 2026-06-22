package sistema_cursos_universitarios.matriculacion;

import sistema_cursos_universitarios.usuarios.Estudiante;
import sistema_cursos_universitarios.planificacion.Materia;
import java.util.ArrayList;

// Agrupa y procesa el récord académico histórico de un estudiante.
public class HistorialAcademico {
    private Estudiante estudiante;
    private ArrayList<RegistroAcademico> registrosPasados;

    // Constructor
    public HistorialAcademico(Estudiante estudiante) {
        this.estudiante = estudiante;
        this.registrosPasados = new ArrayList<>();
    }

    // Getters y Setters
    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public ArrayList<RegistroAcademico> getRegistrosPasados() {
        return registrosPasados;
    }

    public void agregarRegistro(RegistroAcademico registro) {
        if (registro != null) {
            this.registrosPasados.add(registro);
        }
    }

    //Verifica si el estudiante ya aprobó la materia consultada.
    public boolean tieneMateriaAprobada(Materia m) {
        for (RegistroAcademico registro : registrosPasados) {
            if (registro.getMateria().equals(m) && registro.isAprobado()) {
                return true;
            }
        }
        return false;
    }

    //Cuenta cuántas veces ha reprobado una materia específica.
    public int contarIntentos(Materia m) {
        int intentos = 0;
        for (RegistroAcademico registro : registrosPasados) {
            if (registro.getMateria().equals(m) && !registro.isAprobado()) {
                intentos++;
            }
        }
        return intentos;
    }

    // Calcula el promedio de todas las notas del historial.
    public double calcularPromedioHistorico() {
        if (registrosPasados.isEmpty()) {
            return 0.0;
        }
        
        double suma = 0.0;
        for (RegistroAcademico registro : registrosPasados) {
            suma += registro.getNotaFinal();
        }
        return suma / registrosPasados.size();
    }
}