package sistema_cursos_universitarios.menus;

import java.util.Scanner;
import java.util.ArrayList; // IMPORTANTE: Agregado para soportar múltiples horarios
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.planificacion.Materia;
import sistema_cursos_universitarios.planificacion.CategoriaMateria;
import sistema_cursos_universitarios.planificacion.Paralelo;
import sistema_cursos_universitarios.planificacion.Horario;
import sistema_cursos_universitarios.planificacion.DiaSemana;
import sistema_cursos_universitarios.planificacion.BloqueHorario;
import sistema_cursos_universitarios.planificacion.PlanificacionException;
import sistema_cursos_universitarios.usuarios.Administrador;
import sistema_cursos_universitarios.usuarios.GestorUsuarios;
import sistema_cursos_universitarios.usuarios.Profesor;
import sistema_cursos_universitarios.usuarios.Rol;
import sistema_cursos_universitarios.usuarios.OperacionUsuarioException;

public class MenuGestionPlanificacion {
    private GestorPlanificacion gestorPlanificacion;
    private GestorUsuarios gestorUsuarios;
    private Administrador adminEnSesion;
    private Scanner scanner;

    public MenuGestionPlanificacion(GestorPlanificacion gestorPlanificacion, GestorUsuarios gestorUsuarios, Administrador adminEnSesion) {
        this.gestorPlanificacion = gestorPlanificacion;
        this.gestorUsuarios = gestorUsuarios;
        this.adminEnSesion = adminEnSesion;
        this.scanner = new Scanner(System.in);
    }

    public void iniciarMenu() {
        int opcion = 0;
        
        do {
            System.out.println("\n==============================================");
            System.out.println("   MENÚ PLANIFICACIÓN Y OFERTA ACADÉMICA");
            System.out.println("==============================================");
            System.out.println("1. Registrar nueva materia");
            System.out.println("2. Abrir nuevo paralelo");
            System.out.println("3. Asignar/Cambiar profesor a un paralelo");
            System.out.println("4. Mostrar catálogo de materias");
            System.out.println("5. Mostrar oferta académica (Paralelos activos)");
            System.out.println("6. Volver al menú principal");
            System.out.println("==============================================");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1; 
            }

            switch (opcion) {
                case 1:
                    procesarRegistroMateria();
                    break;
                case 2:
                    procesarAperturaParalelo();
                    break;
                case 3:
                    procesarAsignacionProfesor();
                    break;
                case 4:
                    mostrarCatalogoMaterias();
                    break;
                case 5:
                    mostrarOfertaAcademica();
                    break;
                case 6:
                    System.out.println("\nVolviendo al menú principal...");
                    break;
                default:
                    System.out.println("\n[!] Opción inválida. Por favor, intente de nuevo.");
            }
        } while (opcion != 6);
    }

    // Método auxiliar para solicitar datos y registrar una nueva materia.
    private void procesarRegistroMateria() {
        System.out.println("\n--- REGISTRAR NUEVA MATERIA ---");
        System.out.print("Ingrese el código de la materia (ej. FIS202): ");
        String codigo = scanner.nextLine().trim().toUpperCase();

        System.out.print("Ingrese el nombre de la materia: ");
        String nombre = scanner.nextLine().trim();

        System.out.println("Seleccione la categoría de créditos:");
        System.out.println("1. FUERTE / PRINCIPAL (3 Créditos)");
        System.out.println("2. COMPARTIDA / EXTRA (2 Créditos)");
        System.out.println("3. COMPLEMENTARIA (1 Crédito)");
        System.out.print("Opción: ");
        
        String opcionCategoria = scanner.nextLine();
        CategoriaMateria categoria = null;

        switch (opcionCategoria) {
            case "1": categoria = CategoriaMateria.FUERTE_PRINCIPAL;
                break;
            case "2": categoria = CategoriaMateria.COMPARTIDA_EXTRA;
                break;
            case "3": categoria = CategoriaMateria.COMPLEMENTARIA;
                break;
            default:
                System.out.println("\n[!] Selección de categoría inválida. Operación cancelada.");
                return; 
        }

        try {
            Materia nuevaMateria = new Materia(codigo, nombre, categoria);
            gestorPlanificacion.registrarMateria(nuevaMateria);
            System.out.println("\n[EXITO] La materia ha sido registrada correctamente en el catálogo.");
        } catch (PlanificacionException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    //Método auxiliar para solicitar datos y abrir un nuevo paralelo asignándole profesor y múltiples horarios.
    private void procesarAperturaParalelo() {
        System.out.println("\n--- ABRIR NUEVO PARALELO ---");
        
        System.out.print("Ingrese el código de la materia a ofertar: ");
        String codigoMateria = scanner.nextLine().trim().toUpperCase();

        Materia materia = gestorPlanificacion.buscarMateria(codigoMateria);
        if (materia == null) {
            System.out.println("\n[!] La materia ingresada no existe en el catálogo. Operación cancelada.");
            return;
        }

        try {
            System.out.print("Ingrese el número del paralelo (ej. 1, 2, 3): ");
            int numero = Integer.parseInt(scanner.nextLine());

            System.out.print("Ingrese el cupo máximo de estudiantes: ");
            int cupo = Integer.parseInt(scanner.nextLine());

            System.out.print("Ingrese el aula asignada (ej. AULA-101): ");
            String aula = scanner.nextLine().trim();

            // Ciclo para capturar MÚLTIPLES horarios
            ArrayList<Horario> listaHorarios = new ArrayList<>();
            boolean agregarMasHorarios = true;

            System.out.println("\n-- Asignación de Horarios --");
            while (agregarMasHorarios) {
                System.out.println("Seleccione el día de la semana (1.LUN, 2.MAR, 3.MIE, 4.JUE, 5.VIE): ");
                int opcionDia = Integer.parseInt(scanner.nextLine());
                DiaSemana dia = DiaSemana.values()[opcionDia - 1]; 

                System.out.println("Seleccione el bloque horario (1.BLOQUE_1, 2.BLOQUE_2, 3.BLOQUE_3, 4.BLOQUE_4, 5.BLOQUE_5): ");
                int opcionBloque = Integer.parseInt(scanner.nextLine());
                BloqueHorario bloque = BloqueHorario.values()[opcionBloque - 1];

                Horario nuevoHorario = new Horario(dia, bloque);
                
                // Evitamos que agreguen el mismo horario dos veces en el mismo paralelo por error
                if(!listaHorarios.contains(nuevoHorario)) {
                    listaHorarios.add(nuevoHorario);
                    System.out.println("-> Horario agregado: " + nuevoHorario.toString());
                } else {
                    System.out.println("-> [!] Este horario ya fue agregado a la lista actual.");
                }

                
                String respuesta;
                do {
                    System.out.print("¿Desea agregar otro día/bloque a este paralelo? (S/N): ");
                    respuesta = scanner.nextLine().trim().toUpperCase();
                    if (!respuesta.equals("S") && !respuesta.equals(("N")) ) {
                        System.out.println("Error: Entrada inválida. Por favor, ingrese únicamente 'S' o 'N'.");
                    }
                } while (!respuesta.equals("S") && !respuesta.equals("N"));
                if (!respuesta.equals("S")) {
                    agregarMasHorarios = false;
                } else {
                    agregarMasHorarios = true;
                }
            }

            System.out.print("\nIngrese el ID del profesor a asignar (o presione Enter para dejar por asignar): ");
            String idProfesor = scanner.nextLine().trim();
            Profesor profesorAsignado = null;

            if (!idProfesor.isEmpty()) {
                profesorAsignado = (Profesor) gestorUsuarios.autenticarUsuario(idProfesor, Rol.PROFESOR);
            }

            Paralelo nuevoParalelo;
            if (profesorAsignado != null) {
                nuevoParalelo = new Paralelo(numero, materia, cupo, aula, listaHorarios, profesorAsignado);
            } else {
                nuevoParalelo = new Paralelo(numero, materia, cupo, aula, listaHorarios);
            }

            gestorPlanificacion.abrirParalelo(nuevoParalelo);
            System.out.println("\n[EXITO] El paralelo ha sido aperturado correctamente con sus horarios.");

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("\n[ERROR] Formato de número o selección inválida. Operación cancelada.");
        } catch (PlanificacionException | OperacionUsuarioException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private void procesarAsignacionProfesor() {
        System.out.println("\n--- ASIGNAR PROFESOR A PARALELO ---");
        System.out.print("Ingrese el código de la materia: ");
        String codigo = scanner.nextLine().trim().toUpperCase();
    
        try {
            System.out.print("Ingrese el número del paralelo: ");
            int numero = Integer.parseInt(scanner.nextLine());
        
            System.out.print("Ingrese el ID del profesor: ");
            String idProfe = scanner.nextLine().trim();
        
            // Usamos el buscador universal que creamos anteriormente
            Profesor prof = (Profesor) gestorUsuarios.autenticarUsuario(idProfe, Rol.PROFESOR);
        
            gestorPlanificacion.asignarProfesorAParalelo(codigo, numero, prof);
            System.out.println("\n[EXITO] Profesor asignado correctamente al paralelo " + numero + ".");
        
        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }
    
    // Método auxiliar para listar todas las materias en memoria.
    private void mostrarCatalogoMaterias() {
        System.out.println("\n--- CATÁLOGO GENERAL DE MATERIAS ---");
        if (gestorPlanificacion.getListaMaterias().isEmpty()) {
            System.out.println("No hay materias registradas en el sistema.");
            return;
        }

        for (Materia m : gestorPlanificacion.getListaMaterias()) {
            System.out.println(m.toString());
        }
    }

    // Método auxiliar para listar todos los paralelos activos.
    private void mostrarOfertaAcademica() {
        System.out.println("\n--- OFERTA ACADÉMICA VIGENTE ---");
        if (gestorPlanificacion.getListaParalelos().isEmpty()) {
            System.out.println("No hay paralelos aperturados en este momento.");
            return;
        }

        for (Paralelo p : gestorPlanificacion.getListaParalelos()) {
            System.out.println(p.toString());
        }
    }
}