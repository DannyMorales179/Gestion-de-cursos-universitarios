package sistema_cursos_universitarios.menus;

import java.util.Scanner;
import java.util.ArrayList;
import sistema_cursos_universitarios.reportes.GestorReportes;
import sistema_cursos_universitarios.reportes.ResumenRendimientoCurso;
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.planificacion.Materia;
import sistema_cursos_universitarios.planificacion.Paralelo;
import sistema_cursos_universitarios.usuarios.Administrador;
import sistema_cursos_universitarios.usuarios.Estudiante;

// Constructor
public class MenuGestionReportes {
    private GestorReportes gestorReportes;
    private GestorPlanificacion gestorPlanificacion; 
    private Administrador adminEnSesion; 
    private Scanner scanner;

    public MenuGestionReportes(GestorReportes gestorReportes, GestorPlanificacion gestorPlanificacion, Administrador adminEnSesion) {
        this.gestorReportes = gestorReportes;
        this.gestorPlanificacion = gestorPlanificacion;
        this.adminEnSesion = adminEnSesion;
        this.scanner = new Scanner(System.in);
    }

    public void iniciarMenu() {
        int opcion = 0;
        do {
            System.out.println("\n==============================================");
            System.out.println("   MENÚ REPORTES Y ESTADÍSTICAS ACADÉMICAS");
            System.out.println("   Administrador: " + adminEnSesion.getNombre());
            System.out.println("==============================================");
            System.out.println("1. Generar reporte de oferta de profesores");
            System.out.println("2. Generar lista de inscripciones por curso"); // NUEVO REQUISITO
            System.out.println("3. Generar resumen de rendimiento de un paralelo");
            System.out.println("4. Buscar al mejor estudiante de una materia");
            System.out.println("5. Identificar el curso más concurrido");
            System.out.println("6. Generar Kardex académico de un estudiante");
            System.out.println("7. Volver al menú principal");
            System.out.println("==============================================");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1: mostrarReporteOfertaProfesores(); break;
                case 2: mostrarListaInscripcionesPorCurso(); break; // NUEVA LLAMADA
                case 3: mostrarResumenRendimiento(); break;
                case 4: mostrarMejorEstudiantePorMateria(); break;
                case 5: mostrarCursoMasConcurrido(); break;
                case 6: mostrarKardexEstudiante(); break;
                case 7: System.out.println("\nVolviendo al menú principal..."); break;
                default: System.out.println("\n[!] Opción inválida. Por favor, intente de nuevo.");
            }
        } while (opcion != 7);
    }

    // Método auxiliar para mostrar la asignación actual de profesores por paralelo.
    private void mostrarReporteOfertaProfesores() {
        System.out.println("\n--- REPORTE DE OFERTA DE PROFESORES ---");
        ArrayList<String> reporte = gestorReportes.generarReporteOfertaProfesores();
        
        if (reporte.isEmpty()) {
            System.out.println("No hay paralelos ofertados actualmente en el sistema.");
            return;
        }

        for (String linea : reporte) {
            System.out.println(linea);
        }
    }

    // Método auxiliar para mostarar la lista actual de inscripciones por curso.
    private void mostrarListaInscripcionesPorCurso() {
        System.out.println("\n--- LISTA DE INSCRIPCIONES POR CURSO ---");
        System.out.print("Ingrese el código de la materia: ");
        String codigoMateria = scanner.nextLine().trim().toUpperCase();

        try {
            System.out.print("Ingrese el número del paralelo: ");
            int numeroParalelo = Integer.parseInt(scanner.nextLine());
            
            Paralelo p = gestorPlanificacion.buscarParalelo(codigoMateria, numeroParalelo);
            if (p == null) {
                System.out.println("\n[!] El paralelo indicado no existe en la planificación.");
                return;
            }
            
            // Llamamos al GestorReportes para que nos devuelva el String formateado
            String reporte = gestorReportes.generarReporteInscritos(p);
            System.out.println(reporte);
            
        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Formato de número inválido.");
        }
    }
    
    // Método auxiliar para solicitar el paralelo (mostrando opciones previas) y mostrar su resumen estadístico.
    private void mostrarResumenRendimiento() {
        System.out.println("\n--- RESUMEN DE RENDIMIENTO DE UN PARALELO ---");
        
        System.out.println("\n-- Catálogo de Materias --");
        if (gestorPlanificacion.getListaMaterias().isEmpty()) {
            System.out.println("No hay materias registradas en el sistema.");
            return;
        }
        for (Materia m : gestorPlanificacion.getListaMaterias()) {
            System.out.println(String.format("Código: [%s] | %s", m.getCodigo(), m.getNombre()));
        }

        System.out.print("\nIngrese el código de la materia: ");
        String codigoMateria = scanner.nextLine().trim().toUpperCase();

        System.out.println("\n-- Paralelos disponibles --");
        boolean hayParalelos = false;
        for (Paralelo p : gestorPlanificacion.getListaParalelos()) {
            if (p.getMateria().getCodigo().equalsIgnoreCase(codigoMateria)) {
                System.out.println("Paralelo " + p.getNumero() + " | Aula: " + p.getAula());
                hayParalelos = true;
            }
        }

        if (!hayParalelos) {
            System.out.println("Actualmente no hay oferta de paralelos para esta materia.");
            return;
        }

        try {
            System.out.print("\nIngrese el número del paralelo a consultar: ");
            int numeroParalelo = Integer.parseInt(scanner.nextLine());

            ResumenRendimientoCurso resumen = gestorReportes.generarResumenRendimiento(codigoMateria, numeroParalelo);
            
            if (resumen != null) {
                System.out.println("\n" + resumen.toString());
            }

        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Formato de número inválido.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    // Método auxiliar para buscar el rendimiento máximo en todos los paralelos de una materia.
    private void mostrarMejorEstudiantePorMateria() {
        System.out.println("\n--- MEJOR ESTUDIANTE POR MATERIA ---");
        
        System.out.println("\n-- Catálogo de Materias --");
        if (gestorPlanificacion.getListaMaterias().isEmpty()) {
            System.out.println("No hay materias registradas en el sistema.");
            return;
        }
        for (Materia m : gestorPlanificacion.getListaMaterias()) {
            System.out.println(String.format("Código: [%s] | %s", m.getCodigo(), m.getNombre()));
        }

        System.out.print("\nIngrese el código de la materia (ej. COMP102): ");
        String codigoMateria = scanner.nextLine().trim().toUpperCase();

        Materia materia = gestorPlanificacion.buscarMateria(codigoMateria);
        if (materia == null) {
            System.out.println("\n[!] La materia indicada no existe en el catálogo.");
            return;
        }

        Estudiante mejor = gestorReportes.buscarMejorEstudiantePorMateria(materia);
        if (mejor != null) {
            System.out.println("\nEl mejor estudiante de " + materia.getNombre() + " es:");
            System.out.println("ID: " + mejor.getId() + " | Nombre: " + mejor.getNombre());
        } else {
            System.out.println("\nNo existen calificaciones registradas aún para la materia " + materia.getNombre() + ".");
        }
    }

    // Método auxiliar para mostrar el paralelo con la mayor cantidad de inscripciones activas.
    private void mostrarCursoMasConcurrido() {
        System.out.println("\n--- CURSO MÁS CONCURRIDO ---");
        
        Paralelo masConcurrido = gestorReportes.buscarCursoMasConcurrido();
        if (masConcurrido != null) {
            System.out.println("El paralelo con mayor demanda actual es:");
            System.out.println(masConcurrido.toString());
        } else {
            System.out.println("No hay datos de inscripciones suficientes para calcular esta métrica.");
        }
    }

    // Método auxiliar para solicitar el ID de un estudiante e imprimir su Kardex.
    private void mostrarKardexEstudiante() {
        System.out.println("\n--- KARDEX ACADÉMICO ---");
        
        System.out.print("Ingrese el ID del estudiante: ");
        String idEstudiante = scanner.nextLine().trim();

        String kardex = gestorReportes.generarKardex(idEstudiante);
        
        System.out.println("\n" + kardex);
    }
}