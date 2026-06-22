package sistema_cursos_universitarios.reportes;

import sistema_cursos_universitarios.usuarios.GestorUsuarios;
import sistema_cursos_universitarios.usuarios.Estudiante;
import sistema_cursos_universitarios.usuarios.Rol;
import sistema_cursos_universitarios.usuarios.OperacionUsuarioException;
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.planificacion.Paralelo;
import sistema_cursos_universitarios.planificacion.Materia;
import sistema_cursos_universitarios.matriculacion.GestorMatriculacion;
import sistema_cursos_universitarios.matriculacion.Inscripcion;
import sistema_cursos_universitarios.evaluacion.GestorEvaluaciones;
import sistema_cursos_universitarios.evaluacion.Evaluacion;

import java.util.ArrayList;

// Orquestador analítico responsable de extraer y cruzar datos de los módulos transaccionales en tiempo real para generar reportes estadísticos.
public class GestorReportes {
    private GestorUsuarios gestorUsuarios;
    private GestorPlanificacion gestorPlanificacion;
    private GestorMatriculacion gestorMatriculacion;
    private GestorEvaluaciones gestorEvaluaciones;

    // Inyección de dependencias estricta mediante el constructor
    public GestorReportes(GestorUsuarios gestorUsuarios, GestorPlanificacion gestorPlanificacion, 
                          GestorMatriculacion gestorMatriculacion, GestorEvaluaciones gestorEvaluaciones) {
        this.gestorUsuarios = gestorUsuarios;
        this.gestorPlanificacion = gestorPlanificacion;
        this.gestorMatriculacion = gestorMatriculacion;
        this.gestorEvaluaciones = gestorEvaluaciones;
    }

    // Mapea y retorna una lista de cadenas con la asignación actual de profesores por materia.
    public ArrayList<String> generarReporteOfertaProfesores() {
        ArrayList<String> reporte = new ArrayList<>();
        for (Paralelo p : gestorPlanificacion.getListaParalelos()) {
            String nombreProfesor = (p.getProfesorAsignado() != null) ? p.getProfesorAsignado().getNombre() : "Sin asignar";
            reporte.add(String.format("Materia: %s | Paralelo: %d | Profesor: %s", 
                        p.getMateria().getNombre(), p.getNumero(), nombreProfesor));
        }
        return reporte;
    }

    // Extrae las notas y llena las listas de aprobados/reprobados.
    public ResumenRendimientoCurso generarResumenRendimiento(Paralelo p) {
        if (p == null) return null;

        ArrayList<Evaluacion> evaluaciones = gestorEvaluaciones.obtenerEvaluacionesPorParalelo(p);
        
        // Requisito: Total de inscritos
        int totalInscritos = gestorMatriculacion.obtenerInscripcionesPorParalelo(p).size();

        double sumaNotas = 0.0;
        int aprobados = 0;
        int reprobados = 0;
        double notaMaxima = -1.0;
        Estudiante mejorEstudiante = null;

        // Nuevas listas para el requisito
        ArrayList<Estudiante> listaAprobados = new ArrayList<>();
        ArrayList<Estudiante> listaReprobados = new ArrayList<>();

        for (Evaluacion eval : evaluaciones) {
            double nota = eval.getNotaFinal();
            sumaNotas += nota;
            Estudiante est = eval.getInscripcion().getEstudiante();

            if (eval.isAprobado()) {
                aprobados++;
                listaAprobados.add(est); // Guardamos el objeto
            } else {
                reprobados++;
                listaReprobados.add(est); // Guardamos el objeto
            }

            if (nota > notaMaxima) {
                notaMaxima = nota;
                mejorEstudiante = est;
            }
        }

        double promedio = evaluaciones.isEmpty() ? 0.0 : (sumaNotas / evaluaciones.size());

        return new ResumenRendimientoCurso(p, totalInscritos, promedio, aprobados, reprobados,
                mejorEstudiante, notaMaxima, listaAprobados, listaReprobados);
    }

    // Sobrecarga para localizar dinámicamente el paralelo a partir de sus identificadores.
    public ResumenRendimientoCurso generarResumenRendimiento(String codigoMateria, int numeroParalelo) {
        Paralelo paralelo = gestorPlanificacion.buscarParalelo(codigoMateria, numeroParalelo);
        if (paralelo == null) {
            throw new IllegalArgumentException("El paralelo especificado no existe en la planificación académica.");
        }
        return generarResumenRendimiento(paralelo);
    }

    // LISTA DE INSCRIPCIONES POR CURSO
    public String generarReporteInscritos(Paralelo p) {
        if (p == null) return "El paralelo no existe.";

        ArrayList<Inscripcion> inscripciones = gestorMatriculacion.obtenerInscripcionesPorParalelo(p);

        StringBuilder sb = new StringBuilder();
        sb.append("\n--- LISTA DE INSCRITOS ---\n");
        sb.append("Materia: ").append(p.getMateria().getNombre()).append(" | Paralelo: ").append(p.getNumero()).append("\n");
        sb.append("Total de inscritos: ").append(inscripciones.size()).append(" / ").append(p.getCupoMaximo()).append("\n");
        sb.append("--------------------------\n");

        if (inscripciones.isEmpty()) {
            sb.append("No hay estudiantes matriculados en este paralelo.");
        } else {
            for (Inscripcion ins : inscripciones) {
                sb.append("-> ").append(ins.getEstudiante().getNombre())
                  .append(" (ID: ").append(ins.getEstudiante().getId()).append(")\n");
            }
        }
        return sb.toString();
    }
    
    // Cruza información iterando todos los paralelos de una materia para hallar el rendimiento máximo global.
    public Estudiante buscarMejorEstudiantePorMateria(Materia m) {
        if (m == null) return null;

        double notaMaximaGlobal = -1.0;
        Estudiante mejorEstudianteGlobal = null;

        for (Evaluacion eval : gestorEvaluaciones.getListaEvaluaciones()) {
            if (eval.getInscripcion().getParalelo().getMateria().equals(m)) {
                if (eval.getNotaFinal() > notaMaximaGlobal) {
                    notaMaximaGlobal = eval.getNotaFinal();
                    mejorEstudianteGlobal = eval.getInscripcion().getEstudiante();
                }
            }
        }

        return mejorEstudianteGlobal;
    }

    // Contabiliza y compara la cantidad de inscripciones activas de cada paralelo ofertado.
    public Paralelo buscarCursoMasConcurrido() {
        Paralelo cursoMasConcurrido = null;
        int maximaCantidadInscritos = -1;

        for (Paralelo p : gestorPlanificacion.getListaParalelos()) {
            int cantidadInscritos = gestorMatriculacion.obtenerInscripcionesPorParalelo(p).size();
            if (cantidadInscritos > maximaCantidadInscritos) {
                maximaCantidadInscritos = cantidadInscritos;
                cursoMasConcurrido = p;
            }
        }

        return cursoMasConcurrido;
    }

    // Estructura y formatea la hoja de vida académica del estudiante (Calificaciones e Inscripciones en curso).
    public String generarKardex(Estudiante e) {
        if (e == null) return "Estudiante no válido.";

        StringBuilder kardex = new StringBuilder();
        kardex.append("=== KARDEX ACADÉMICO ===\n");
        kardex.append("Estudiante: ").append(e.getNombre()).append(" (ID: ").append(e.getId()).append(")\n");
        kardex.append("Carrera: ").append(e.getCarrera()).append("\n");
        kardex.append("--------------------------------------------------\n");
        
        kardex.append("MATERIAS CURSADAS Y CALIFICADAS:\n");
        boolean poseeCalificaciones = false;
        for (Evaluacion eval : gestorEvaluaciones.getListaEvaluaciones()) {
            if (eval.getInscripcion().getEstudiante().equals(e)) {
                kardex.append(eval.toString()).append("\n");
                poseeCalificaciones = true;
            }
        }
        if (!poseeCalificaciones) {
            kardex.append("No posee calificaciones asentadas.\n");
        }

        kardex.append("--------------------------------------------------\n");
        kardex.append("MATERIAS EN CURSO (SIN CALIFICAR):\n");
        boolean poseeInscripcionesActivas = false;
        for (Inscripcion ins : gestorMatriculacion.getListaInscripciones()) {
            if (ins.getEstudiante().equals(e)) {
                // Filtramos para mostrar solo las que no tienen una evaluación final aún
                if (gestorEvaluaciones.buscarEvaluacion(ins) == null) {
                    kardex.append("Materia: ").append(ins.getParalelo().getMateria().getNombre())
                          .append(" | Paralelo: ").append(ins.getParalelo().getNumero()).append("\n");
                    poseeInscripcionesActivas = true;
                }
            }
        }
        if (!poseeInscripcionesActivas) {
            kardex.append("No posee materias en curso sin calificar.\n");
        }
        kardex.append("==================================================\n");

        return kardex.toString();
    }

    // Sobrecarga que permite obtener el Kardex directamente desde el teclado validando al usuario.

    public String generarKardex(String idEstudiante) {
        try {
            // Utilizamos el gestor inyectado para garantizar que el ID exista y pertenezca a un estudiante
            Estudiante estudiante = (Estudiante) gestorUsuarios.autenticarUsuario(idEstudiante, Rol.ESTUDIANTE);
            return generarKardex(estudiante);
        } catch (OperacionUsuarioException ex) {
            return "Error al generar el Kardex: " + ex.getMessage();
        }
    }
}