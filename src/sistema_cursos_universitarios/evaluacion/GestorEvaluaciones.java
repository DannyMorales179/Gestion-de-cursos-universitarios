package sistema_cursos_universitarios.evaluacion;

import sistema_cursos_universitarios.matriculacion.Inscripcion;
import sistema_cursos_universitarios.matriculacion.GestorMatriculacion;
import sistema_cursos_universitarios.planificacion.Paralelo;

import java.util.ArrayList;

//Controlador central encargado de administrar, registrar y modificar las calificaciones.
public class GestorEvaluaciones {
    private ArrayList<Evaluacion> listaEvaluaciones;

    // Constructor
    public GestorEvaluaciones() {
        this.listaEvaluaciones = new ArrayList<>();
    }

    //Carga datos de prueba asociando calificaciones a las inscripciones de ejemplo.
    public void cargarDatosPrueba(GestorMatriculacion gestorMatriculacion) {
        try {
            ArrayList<Inscripcion> inscripcionesActivas = gestorMatriculacion.getListaInscripciones();
            
            if (inscripcionesActivas.size() > 0) {
                // Se asienta un 9.5 (Aprobado) a la primera inscripción de prueba
                registrarCalificacion(inscripcionesActivas.get(0), 9.5);
            }
            if (inscripcionesActivas.size() > 1) {
                // Se asienta un 5.0 (Reprobado) a la segunda inscripción de prueba
                registrarCalificacion(inscripcionesActivas.get(1), 5.0);
            }
            if (inscripcionesActivas.size() > 2) {
                // Se asienta un 7.0 (Aprobado al límite) a la tercera inscripción de prueba
                registrarCalificacion(inscripcionesActivas.get(2), 7.0);
            }
        } catch (EvaluacionException e) {
            System.err.println("Error al cargar calificaciones de prueba: " + e.getMessage());
        }
    }

    //Registra una nueva calificación asegurándose de que no exista un duplicado.
    public void registrarCalificacion(Inscripcion inscripcion, double nota) throws EvaluacionException {
        if (inscripcion == null) {
            throw new EvaluacionException("Error: La inscripción recibida es nula.");
        }
        
        if (buscarEvaluacion(inscripcion) != null) {
            throw new EvaluacionException("Error: Este estudiante ya posee una calificación registrada para este paralelo.");
        }

        // La clase Evaluacion se encargará de lanzar la excepción si la nota es < 0 o > 10
        Evaluacion nuevaEvaluacion = new Evaluacion(inscripcion, nota);
        listaEvaluaciones.add(nuevaEvaluacion);
    }

    // Modifica una calificación previamente ingresada.
    public void modificarCalificacion(Inscripcion inscripcion, double nuevaNota) throws EvaluacionException {
        Evaluacion evaluacionExistente = buscarEvaluacion(inscripcion);
        if (evaluacionExistente == null) {
            throw new EvaluacionException("Error: No existe una calificación registrada para este estudiante en este paralelo.");
        }
        
        // El setter aplicará nuevamente la regla de negocio del rango de notas
        evaluacionExistente.setNotaFinal(nuevaNota);
    }

    // Busca una evaluación específica utilizando la inscripción como criterio.
    public Evaluacion buscarEvaluacion(Inscripcion inscripcion) {
        for (Evaluacion eval : listaEvaluaciones) {
            if (eval.getInscripcion().equals(inscripcion)) {
                return eval;
            }
        }
        return null;
    }

    // Filtra y retorna todas las evaluaciones que pertenecen a un mismo paralelo (Útil para el Módulo de Reportes).
    public ArrayList<Evaluacion> obtenerEvaluacionesPorParalelo(Paralelo paralelo) {
        ArrayList<Evaluacion> filtradas = new ArrayList<>();
        if (paralelo != null) {
            for (Evaluacion eval : listaEvaluaciones) {
                if (eval.getInscripcion().getParalelo().equals(paralelo)) {
                    filtradas.add(eval);
                }
            }
        }
        return filtradas;
    }

    public ArrayList<Evaluacion> getListaEvaluaciones() {
        return listaEvaluaciones;
    }
}