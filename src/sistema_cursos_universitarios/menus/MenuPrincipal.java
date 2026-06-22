package sistema_cursos_universitarios.menus;

import java.util.Scanner;
import sistema_cursos_universitarios.usuarios.GestorUsuarios;
import sistema_cursos_universitarios.usuarios.Persona;
import sistema_cursos_universitarios.usuarios.Administrador;
import sistema_cursos_universitarios.usuarios.Profesor;
import sistema_cursos_universitarios.usuarios.Estudiante;
import sistema_cursos_universitarios.usuarios.Rol;
import sistema_cursos_universitarios.usuarios.OperacionUsuarioException;
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.matriculacion.GestorMatriculacion;
import sistema_cursos_universitarios.evaluacion.GestorEvaluaciones;
import sistema_cursos_universitarios.reportes.GestorReportes;

public class MenuPrincipal {
    private GestorUsuarios gestorUsuarios;
    private GestorPlanificacion gestorPlanificacion;
    private GestorMatriculacion gestorMatriculacion;
    private GestorEvaluaciones gestorEvaluaciones;
    private GestorReportes gestorReportes;
    private Scanner scanner;
    private Persona usuarioLogueado;

    // Constructor
    public MenuPrincipal(GestorUsuarios gestorUsuarios, GestorPlanificacion gestorPlanificacion, 
                         GestorMatriculacion gestorMatriculacion, GestorEvaluaciones gestorEvaluaciones, 
                         GestorReportes gestorReportes) {
        this.gestorUsuarios = gestorUsuarios;
        this.gestorPlanificacion = gestorPlanificacion;
        this.gestorMatriculacion = gestorMatriculacion;
        this.gestorEvaluaciones = gestorEvaluaciones;
        this.gestorReportes = gestorReportes;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        boolean salirDelSistema = false;

        do {
            usuarioLogueado = mostrarPantallaLogin();

            if (usuarioLogueado != null) {
                // Enrutador dinámico según el Rol
                switch (usuarioLogueado.getRol()) {
                    case ADMINISTRADOR:
                        salirDelSistema = mostrarMenuAdministrador();
                        break;
                    case PROFESOR:
                        salirDelSistema = mostrarMenuProfesor();
                        break;
                    case ESTUDIANTE:
                        salirDelSistema = mostrarMenuEstudiante();
                        break;
                }
            } else {
                // Si retorna null, el usuario decidió salir desde la pantalla de login
                salirDelSistema = true; 
            }
        } while (!salirDelSistema);

        System.out.println("\nGracias por utilizar el Sistema de Gestión de Cursos Universitarios. ¡Hasta pronto!");
    }

    // Pantalla de Inicio de Sesión
    private Persona mostrarPantallaLogin() {
        while (true) {
            System.out.println("\n==============================================");
            System.out.println(" SISTEMA DE GESTIÓN DE CURSOS UNIVERSITARIOS");
            System.out.println("==============================================");
            System.out.println("1. Iniciar Sesión");
            System.out.println("2. Salir del sistema");
            System.out.print("Seleccione una opción: ");

            String opcion = scanner.nextLine().trim();

            if (opcion.equals("2")) {
                return null;
            } else if (opcion.equals("1")) {
                System.out.print("\nIngrese su número de ID: ");
                String id = scanner.nextLine().trim();
                System.out.print("Contraseña: ");
                String pass = scanner.nextLine().trim();

                System.out.println("Seleccione su rol:");
                System.out.println("1. ADMINISTRADOR");
                System.out.println("2. PROFESOR");
                System.out.println("3. ESTUDIANTE");
                System.out.print("Opción de rol: ");
                
                String opcionRol = scanner.nextLine().trim();
                Rol rolEsperado = null;

                switch (opcionRol) {
                    case "1": rolEsperado = Rol.ADMINISTRADOR; break;
                    case "2": rolEsperado = Rol.PROFESOR; break;
                    case "3": rolEsperado = Rol.ESTUDIANTE; break;
                    default:
                        System.out.println("\n[!] Selección de rol inválida.");
                        continue;
                }

                try {
                    Persona usuario = gestorUsuarios.autenticarUsuario(id, pass, rolEsperado);
                    System.out.println("\n[EXITO] ¡Bienvenido(a), " + usuario.getNombre() + "!");
                    return usuario;
                } catch (OperacionUsuarioException e) {
                    System.out.println("\n[ERROR DE AUTENTICACIÓN] " + e.getMessage());
                }
            } else {
                System.out.println("\n[!] Opción inválida.");
            }
        }
    }

    // Panel de Administrador
    private boolean mostrarMenuAdministrador() {
        int opcion = 0;
        do {
            System.out.println("\n==============================================");
            System.out.println("   PANEL DE ADMINISTRADOR");
            System.out.println("==============================================");
            System.out.println("1. Gestión de Usuarios y Accesos");
            System.out.println("2. Planificación y Oferta Académica");
            System.out.println("3. Reportes y Estadísticas");
            System.out.println("4. Cerrar Sesión");
            System.out.println("5. Salir del Sistema");
            System.out.println("==============================================");
            System.out.print("Seleccione un módulo: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1:
                        new MenuGestionUsuarios(gestorUsuarios, (Administrador) usuarioLogueado).iniciarMenu();
                        break;
                    case 2:
                        new MenuGestionPlanificacion(gestorPlanificacion, gestorUsuarios, (Administrador) usuarioLogueado).iniciarMenu();
                        break;
                    case 3:
                        new MenuGestionReportes(gestorReportes, gestorPlanificacion, (Administrador) usuarioLogueado).iniciarMenu();
                        break;
                    case 4:
                        System.out.println("\nCerrando sesión...");
                        return false; 
                    case 5:
                        return true; 
                    default:
                        System.out.println("\n[!] Opción inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("\n[!] Entrada inválida.");
            }
        } while (true);
    }

    private boolean mostrarMenuProfesor() {
        int opcion = 0;
        do {
            System.out.println("\n==============================================");
            System.out.println("   PANEL DE PROFESOR");
            System.out.println("==============================================");
            System.out.println("1. Evaluación y Calificaciones");
            System.out.println("2. Cerrar Sesión");
            System.out.println("3. Salir del Sistema");
            System.out.println("==============================================");
            System.out.print("Seleccione un módulo: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1:
                        new MenuGestionCalificaciones(gestorEvaluaciones, gestorMatriculacion, gestorPlanificacion, gestorReportes, (Profesor) usuarioLogueado).iniciarMenu();
                        break;
                    case 2:
                        System.out.println("\nCerrando sesión...");
                        return false;
                    case 3:
                        return true;
                    default:
                        System.out.println("\n[!] Opción inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("\n[!] Entrada inválida.");
            }
        } while (true);
    }

    private boolean mostrarMenuEstudiante() {
        int opcion = 0;
        do {
            System.out.println("\n==============================================");
            System.out.println("   PANEL DE ESTUDIANTE");
            System.out.println("==============================================");
            System.out.println("1. Matriculación e Inscripciones");
            System.out.println("2. Cerrar Sesión");
            System.out.println("3. Salir del Sistema");
            System.out.println("==============================================");
            System.out.print("Seleccione un módulo: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1:
                        new MenuGestionMatriculacion(gestorMatriculacion, gestorPlanificacion, (Estudiante) usuarioLogueado).iniciarMenu();
                        break;
                    case 2:
                        System.out.println("\nCerrando sesión...");
                        return false;
                    case 3:
                        return true;
                    default:
                        System.out.println("\n[!] Opción inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("\n[!] Entrada inválida.");
            }
        } while (true);
    }
}