package sistema_cursos_universitarios.menus;

import java.util.Scanner;
import java.util.ArrayList;
import sistema_cursos_universitarios.evaluacion.GestorEvaluaciones;
import sistema_cursos_universitarios.evaluacion.Evaluacion;
import sistema_cursos_universitarios.evaluacion.EvaluacionException;
import sistema_cursos_universitarios.matriculacion.GestorMatriculacion;
import sistema_cursos_universitarios.matriculacion.Inscripcion;
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.planificacion.Paralelo;
import sistema_cursos_universitarios.planificacion.Materia;
import sistema_cursos_universitarios.usuarios.Profesor;
import sistema_cursos_universitarios.reportes.GestorReportes;
import sistema_cursos_universitarios.reportes.ResumenRendimientoCurso;

public class MenuGestionCalificaciones {

    private GestorEvaluaciones gestorEvaluaciones;
    private GestorMatriculacion gestorMatriculacion;
    private GestorPlanificacion gestorPlanificacion;
    private GestorReportes gestorReportes; // NUEVO: Para usar los reportes
    private Profesor profesorEnSesion;
    private Scanner scanner;

    // Constructor
    
    public MenuGestionCalificaciones(GestorEvaluaciones gestorEvaluaciones,
                                     GestorMatriculacion gestorMatriculacion, GestorPlanificacion gestorPlanificacion,
                                     GestorReportes gestorReportes, Profesor profesorEnSesion) {
        this.gestorEvaluaciones = gestorEvaluaciones;
        this.gestorMatriculacion = gestorMatriculacion;
        this.gestorPlanificacion = gestorPlanificacion;
        this.gestorReportes = gestorReportes;
        this.profesorEnSesion = profesorEnSesion;
        this.scanner = new Scanner(System.in);
    }

    public void iniciarMenu() {
        int opcion = 0;
        do {
            System.out.println("\n==============================================");
            System.out.println("   MENÚ EVALUACIÓN Y GESTIÓN DE CLASE");
            System.out.println("   Profesor: " + profesorEnSesion.getNombre());
            System.out.println("==============================================");
            System.out.println("1. Registrar calificación (Asentar nota final)");
            System.out.println("2. Modificar calificación existente");
            System.out.println("3. Consultar acta de calificaciones de un paralelo");
            System.out.println("4. Ver lista de estudiantes inscritos de mis paralelos"); // NUEVO
            System.out.println("5. Ver resumen de rendimiento de mis paralelos"); // NUEVO
            System.out.println("6. Volver al menú principal");
            System.out.println("==============================================");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1: procesarRegistroCalificacion(); break;
                case 2: procesarModificacionCalificacion(); break;
                case 3: mostrarCalificacionesPorParalelo(); break;
                case 4: mostrarListaInscritosMiParalelo(); break;
                case 5: mostrarResumenMiParalelo(); break;
                case 6: System.out.println("\nVolviendo al menú principal..."); break;
                default: System.out.println("\n[!] Opción inválida. Por favor, intente de nuevo.");
            }
        } while (opcion != 6);
    }

    // Método reutilizable con validación estricta de permisos
    private Paralelo obtenerMiParaleloAutorizado() {
        // 1. Ayuda visual: Listar las materias que le pertenecen al profesor en sesión
        System.out.println("\n-- Mis Paralelos Asignados --");
        boolean tieneParalelos = false;
        
        for (Paralelo p : gestorPlanificacion.getListaParalelos()) {
            if (p.getProfesorAsignado() != null && p.getProfesorAsignado().equals(profesorEnSesion)) {
                System.out.println(String.format("Código: [%s] | Materia: %s | Paralelo: %d", 
                    p.getMateria().getCodigo(), p.getMateria().getNombre(), p.getNumero()));
                tieneParalelos = true;
            }
        }
        
        if (!tieneParalelos) {
            System.out.println("Actualmente no tiene paralelos asignados a su cargo.");
            return null; // Cortamos la operación si no tiene clases
        }

        // 2. Pedir datos basándose en la lista mostrada
        System.out.print("\nIngrese el código de la materia (ej. COMP102): ");
        String codigoMateria = scanner.nextLine().trim().toUpperCase();
        
        try {
            System.out.print("Ingrese el número del paralelo: ");
            int numeroParalelo = Integer.parseInt(scanner.nextLine());

            Paralelo paralelo = gestorPlanificacion.buscarParalelo(codigoMateria, numeroParalelo);

            if (paralelo == null) {
                System.out.println("\n[!] El paralelo indicado no existe en la planificación general.");
                return null;
            }

            // 3. REGLA DE NEGOCIO: Validar que sea el titular (Seguridad extra)
            if (paralelo.getProfesorAsignado() == null || !paralelo.getProfesorAsignado().equals(profesorEnSesion)) {
                System.out.println("\n[ERROR DE PERMISOS] Operación denegada. Usted no es el profesor titular de este paralelo y no puede acceder a esta información.");
                return null;
            }

            return paralelo;

        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Formato numérico inválido.");
            return null;
        }
    }

    // Ver inscritos de su clase
    private void mostrarListaInscritosMiParalelo() {
        System.out.println("\n--- MI LISTA DE CLASE ---");
        Paralelo miParalelo = obtenerMiParaleloAutorizado();
        if (miParalelo != null) {
            // Reutilizamos el reporte del administrador, ya que la seguridad se validó arriba
            String reporte = gestorReportes.generarReporteInscritos(miParalelo);
            System.out.println(reporte);
        }
    }

    // Ver estadísticas de su clase
    private void mostrarResumenMiParalelo() {
        System.out.println("\n--- ESTADÍSTICAS DE MI PARALELO ---");
        Paralelo miParalelo = obtenerMiParaleloAutorizado();
        if (miParalelo != null) {
            ResumenRendimientoCurso resumen = gestorReportes.generarResumenRendimiento(miParalelo);
            if (resumen != null) {
                System.out.println("\n" + resumen.toString());
            } else {
                System.out.println("\n[!] Aún no hay datos para procesar el reporte.");
            }
        }
    }

    // Método auxiliar para buscar la inscripción (Ligeramente adaptado para usar el nuevo método seguro)
    private Inscripcion obtenerInscripcionSeleccionada() {
        Paralelo paraleloAutorizado = obtenerMiParaleloAutorizado();
        if (paraleloAutorizado == null) return null;

        ArrayList<Inscripcion> inscripciones = gestorMatriculacion.obtenerInscripcionesPorParalelo(paraleloAutorizado);
        if (inscripciones.isEmpty()) {
            System.out.println("\n[!] No hay estudiantes matriculados en este paralelo.");
            return null;
        }

        System.out.println("\n-- Lista de Estudiantes --");
        for (Inscripcion ins : inscripciones) {
            System.out.println("- ID: " + ins.getEstudiante().getId() + " | Nombre: " + ins.getEstudiante().getNombre());
        }

        System.out.print("\nIngrese el ID del estudiante a gestionar: ");
        String idEstudiante = scanner.nextLine().trim();

        for (Inscripcion ins : inscripciones) {
            if (ins.getEstudiante().getId().equals(idEstudiante)) {
                return ins;
            }
        }

        System.out.println("\n[!] El estudiante con ID " + idEstudiante + " no se encuentra en esta lista.");
        return null;
    }

    // Método auxiliar para registrar una nueva nota final.
    private void procesarRegistroCalificacion() {
        System.out.println("\n--- REGISTRO DE CALIFICACIÓN ---");
        Inscripcion inscripcionSeleccionada = obtenerInscripcionSeleccionada();
        if (inscripcionSeleccionada == null) return;

        try {
            System.out.print("Ingrese la nota final obtenida (0.0 a 10.0): ");
            double nota = Double.parseDouble(scanner.nextLine().replace(",", "."));

            gestorEvaluaciones.registrarCalificacion(inscripcionSeleccionada, nota);
            System.out.println("\n[EXITO] La calificación ha sido asentada correctamente.");

        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] El formato de la nota ingresada no es válido.");
        } catch (EvaluacionException e) {
            System.out.println("\n[ERROR DE NEGOCIO] " + e.getMessage());
        }
    }

    // Método auxiliar para modificar una nota previamente registrada.
    private void procesarModificacionCalificacion() {
        System.out.println("\n--- MODIFICACIÓN DE CALIFICACIÓN ---");
        Inscripcion inscripcionSeleccionada = obtenerInscripcionSeleccionada();
        if (inscripcionSeleccionada == null) return;

        try {
            System.out.print("Ingrese la NUEVA nota final (0.0 a 10.0): ");
            double nuevaNota = Double.parseDouble(scanner.nextLine().replace(",", "."));

            gestorEvaluaciones.modificarCalificacion(inscripcionSeleccionada, nuevaNota);
            System.out.println("\n[EXITO] La calificación ha sido actualizada en el acta.");

        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] El formato de la nota ingresada no es válido.");
        } catch (EvaluacionException e) {
            System.out.println("\n[ERROR DE NEGOCIO] " + e.getMessage());
        }
    }

    // Método auxiliar para imprimir el acta de notas de un paralelo.
    private void mostrarCalificacionesPorParalelo() {
        System.out.println("\n--- ACTA DE CALIFICACIONES ---");
        Paralelo paraleloAutorizado = obtenerMiParaleloAutorizado();
        if (paraleloAutorizado == null) return;

        ArrayList<Evaluacion> listaActa = gestorEvaluaciones.obtenerEvaluacionesPorParalelo(paraleloAutorizado);

        if (listaActa.isEmpty()) {
            System.out.println("\n[!] Aún no existen calificaciones asentadas en este paralelo.");
            return;
        }

        System.out.println("\nDetalle de Evaluaciones para " + paraleloAutorizado.getMateria().getNombre() + " (Paralelo " + paraleloAutorizado.getNumero() + "):");
        for (Evaluacion eval : listaActa) {
            System.out.println(eval.toString());
        }
    }
}