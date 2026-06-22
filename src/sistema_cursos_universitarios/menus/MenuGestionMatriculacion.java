package sistema_cursos_universitarios.menus;

import java.util.Scanner;
import sistema_cursos_universitarios.matriculacion.GestorMatriculacion;
import sistema_cursos_universitarios.matriculacion.ResultadoMatricula;
import sistema_cursos_universitarios.matriculacion.Inscripcion;
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.planificacion.Paralelo;
import sistema_cursos_universitarios.planificacion.Materia; // Agregado para listar materias
import sistema_cursos_universitarios.usuarios.Estudiante;

public class MenuGestionMatriculacion {
    private GestorMatriculacion gestorMatriculacion;
    private GestorPlanificacion gestorPlanificacion;
    private Estudiante estudianteEnSesion;
    private Scanner scanner;

    public MenuGestionMatriculacion(GestorMatriculacion gestorMatriculacion, GestorPlanificacion gestorPlanificacion, Estudiante estudianteEnSesion) {
        this.gestorMatriculacion = gestorMatriculacion;
        this.gestorPlanificacion = gestorPlanificacion;
        this.estudianteEnSesion = estudianteEnSesion;
        this.scanner = new Scanner(System.in);
    }

    public void iniciarMenu() {
        int opcion = 0;
        
        do {
            System.out.println("\n==============================================");
            System.out.println("   MENÚ MATRICULACIÓN E INSCRIPCIONES");
            System.out.println("   Usuario actual: " + estudianteEnSesion.getNombre());
            System.out.println("==============================================");
            System.out.println("1. Matricularse en un paralelo");
            System.out.println("2. Consultar mis inscripciones actuales");
            System.out.println("3. Volver al menú principal");
            System.out.println("==============================================");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1; 
            }

            switch (opcion) {
                case 1:
                    procesarInscripcionParalelo();
                    break;
                case 2:
                    mostrarInscripcionesEstudiante();
                    break;
                case 3:
                    System.out.println("\nVolviendo al menú principal...");
                    break;
                default:
                    System.out.println("\n[!] Opción inválida. Por favor, intente de nuevo.");
            }
        } while (opcion != 3);
    }

    // Método auxiliar para solicitar datos e intentar registrar una matrícula.
    // Lista las materias y sus paralelos de forma dinámica antes de la elección.
    private void procesarInscripcionParalelo() {
        System.out.println("\n--- REGISTRO DE MATRÍCULA ---");
        
        // 1. Mostrar lista general de materias
        System.out.println("\n-- Catálogo de Materias --");
        if (gestorPlanificacion.getListaMaterias().isEmpty()) {
            System.out.println("No hay materias registradas en el sistema en este momento.");
            return;
        }
        
        for (Materia m : gestorPlanificacion.getListaMaterias()) {
            System.out.println(String.format("Código: [%s] | %s", m.getCodigo(), m.getNombre()));
        }

        // 2. Elegir materia
        System.out.print("\nIngrese el código de la materia que desea tomar (ej. COMP102): ");
        String codigoMateria = scanner.nextLine().trim().toUpperCase();

        Materia materiaSeleccionada = gestorPlanificacion.buscarMateria(codigoMateria);
        if (materiaSeleccionada == null) {
            System.out.println("\n[!] El código ingresado no corresponde a ninguna materia del catálogo. Operación cancelada.");
            return;
        }

        // 3. Filtrar y mostrar los paralelos específicos de esa materia
        System.out.println("\n-- Paralelos disponibles para " + materiaSeleccionada.getNombre() + " --");
        boolean hayParalelos = false;
        
        for (Paralelo p : gestorPlanificacion.getListaParalelos()) {
            if (p.getMateria().getCodigo().equalsIgnoreCase(codigoMateria)) {
                System.out.println(p.toString());
                hayParalelos = true;
            }
        }

        if (!hayParalelos) {
            System.out.println("Actualmente no hay oferta de paralelos para esta materia. Operación cancelada.");
            return;
        }

        // 4. Elegir paralelo y procesar matrícula
        try {
            System.out.print("\nIngrese el número del paralelo en el que desea inscribirse: ");
            int numeroParalelo = Integer.parseInt(scanner.nextLine());

            Paralelo paraleloSeleccionado = gestorPlanificacion.buscarParalelo(codigoMateria, numeroParalelo);
            
            if (paraleloSeleccionado == null) {
                System.out.println("\n[!] El paralelo ingresado no existe en la oferta académica actual. Operación cancelada.");
                return;
            }

            ResultadoMatricula resultado = gestorMatriculacion.procesarMatricula(estudianteEnSesion, paraleloSeleccionado);

            switch (resultado) {
                case EXITO:
                    System.out.println("\n[EXITO] Matrícula registrada correctamente en el sistema.");
                    break;
                case ERROR_ESTUDIANTE_INACTIVO:
                    System.out.println("\n[ERROR] No se pudo matricular. Su estado de estudiante se encuentra inactivo.");
                    break;
                case ERROR_SIN_CUPOS:
                    System.out.println("\n[ERROR] El paralelo seleccionado ya no cuenta con cupos disponibles.");
                    break;
                case ERROR_CRUCE_HORARIO:
                    System.out.println("\n[ERROR] Existe un cruce de horarios con otra materia en la que ya está inscrito.");
                    break;
                case ERROR_PRERREQUISITOS:
                    System.out.println("\n[ERROR] No cumple con los prerrequisitos necesarios o ya se encuentra inscrito en esta materia.");
                    break;
                case ERROR_LIMITE_INTENTOS:
                    System.out.println("\n[ERROR] Se ha excedido el límite de 3 intentos permitidos para cursar esta materia.");
                    break;
                case ERROR_LIMITE_CREDITOS:
                    System.out.println("\n[ERROR] Esta inscripción excede el límite máximo de 15 créditos por semestre.");
                    break;
            }

        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Formato de número de paralelo inválido. Operación cancelada.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR DEL SISTEMA] " + e.getMessage());
        }
    }

    //Método auxiliar para consultar las materias en las que el estudiante actual está inscrito.
    private void mostrarInscripcionesEstudiante() {
        System.out.println("\n--- MIS INSCRIPCIONES ACTUALES ---");
        
        boolean tieneInscripciones = false;
        
        for (Inscripcion ins : gestorMatriculacion.getListaInscripciones()) {
            if (ins.getEstudiante().equals(estudianteEnSesion)) {
                System.out.println(ins.getParalelo().toString());
                tieneInscripciones = true;
            }
        }
        
        if (!tieneInscripciones) {
            System.out.println("Actualmente no se encuentra inscrito en ningún paralelo.");
        }
    }
}