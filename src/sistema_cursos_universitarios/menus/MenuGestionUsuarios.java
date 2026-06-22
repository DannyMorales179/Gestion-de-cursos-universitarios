package sistema_cursos_universitarios.menus;

import java.util.Scanner;
import java.util.ArrayList;
import sistema_cursos_universitarios.usuarios.GestorUsuarios;
import sistema_cursos_universitarios.usuarios.OperacionUsuarioException;
import sistema_cursos_universitarios.usuarios.Administrador;
import sistema_cursos_universitarios.usuarios.Profesor;
import sistema_cursos_universitarios.usuarios.Estudiante;
import sistema_cursos_universitarios.usuarios.Persona;

public class MenuGestionUsuarios {

    private GestorUsuarios gestorUsuarios;
    private Administrador adminEnSesion;
    private Scanner scanner;

    public MenuGestionUsuarios(GestorUsuarios gestorUsuarios, Administrador adminEnSesion) {
        this.gestorUsuarios = gestorUsuarios;
        this.adminEnSesion = adminEnSesion;
        this.scanner = new Scanner(System.in);
    }

    public void iniciarMenu() {
        int opcion = 0;
        do {
            System.out.println("\n==============================================");
            System.out.println("   MENÚ GESTIÓN DE USUARIOS Y ACCESOS");
            System.out.println("==============================================");
            System.out.println("1. Registrar nuevo Profesor");
            System.out.println("2. Registrar nuevo Estudiante");
            System.out.println("3. Cambiar Estado de un Estudiante");
            System.out.println("4. Imprimir directorio de usuarios");
            System.out.println("5. Volver al menú principal");
            System.out.println("==============================================");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    procesarRegistroProfesor();
                    break;
                case 2:
                    procesarRegistroEstudiante();
                    break;
                case 3:
                    procesarCambioEstadoEstudiante();
                    break;
                case 4:
                    mostrarTodosLosUsuarios();
                    break;
                case 5:
                    System.out.println("\nVolviendo al menú principal...");
                    break;
                default:
                    System.out.println("\n[!] Opción inválida. Por favor, intente de nuevo.");
            }
        } while (opcion != 5);
    }

    // Nuevo método para registrar profesores
    private void procesarRegistroProfesor() {
        System.out.println("\n--- REGISTRAR NUEVO PROFESOR ---");
        System.out.print("Ingrese el ID del profesor: ");
        String id = scanner.nextLine().trim();
        System.out.print("Ingrese el nombre completo: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Ingrese la especialidad: ");
        String especialidad = scanner.nextLine().trim();
        System.out.print("Asigne una contraseña de acceso: ");
        String password = scanner.nextLine().trim();

        try {
            // El orden depende de tu constructor: id, nombre, especialidad, password
            Profesor nuevoProfesor = new Profesor(id, nombre, especialidad, password);
            gestorUsuarios.registrarUsuario(nuevoProfesor);
            System.out.println("\n[EXITO] Profesor registrado correctamente en el sistema.");
        } catch (OperacionUsuarioException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    // Nuevo método para registrar estudiantes
    private void procesarRegistroEstudiante() {
        System.out.println("\n--- REGISTRAR NUEVO ESTUDIANTE ---");
        System.out.print("Ingrese el ID (Matrícula) del estudiante: ");
        String id = scanner.nextLine().trim();
        System.out.print("Ingrese el nombre completo: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Ingrese la carrera: ");
        String carrera = scanner.nextLine().trim();
        System.out.print("Asigne una contraseña de acceso: ");
        String password = scanner.nextLine().trim();

        try {
            // El orden depende de tu constructor: id, nombre, carrera, password
            Estudiante nuevoEstudiante = new Estudiante(id, nombre, carrera, password);
            gestorUsuarios.registrarUsuario(nuevoEstudiante);
            System.out.println("\n[EXITO] Estudiante matriculado correctamente en el sistema base.");
        } catch (OperacionUsuarioException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    // Nuevo método para listar todos los usuarios
    private void mostrarTodosLosUsuarios() {
        System.out.println("\n--- DIRECTORIO GENERAL DE USUARIOS ---");
        ArrayList<Persona> lista = gestorUsuarios.getListaUsuarios();
        
        if (lista.isEmpty()) {
            System.out.println("No hay usuarios registrados en el sistema.");
            return;
        }
        
        for (Persona p : lista) {
            // Se utiliza el método toString() sobreescrito en cada clase hija
            System.out.println(p.toString());
        }
        System.out.println("--------------------------------------");
        System.out.println("Total de usuarios registrados: " + lista.size());
    }

    // Método original conservado intacto
    private void procesarCambioEstadoEstudiante() {
        System.out.println("\n--- CAMBIAR ESTADO DE ESTUDIANTE ---");
        System.out.print("Ingrese el ID del estudiante a modificar: ");
        String idEstudiante = scanner.nextLine().trim();

        System.out.println("Seleccione el nuevo estado para el estudiante:");
        System.out.println("1. Activo (Habilitar)");
        System.out.println("2. Inactivo (Deshabilitar)");
        System.out.print("Opción de estado: ");
        
        String opcionEstado = scanner.nextLine().trim();
        boolean nuevoEstado;
        
        if (opcionEstado.equals("1")) {
            nuevoEstado = true;
        } else if (opcionEstado.equals("2")) {
            nuevoEstado = false;
        } else {
            System.out.println("\n[!] Opción de estado inválida. Operación cancelada.");
            return;
        }

        try {
            boolean exito = gestorUsuarios.cambiarEstadoEstudiante(idEstudiante, nuevoEstado);
            if (exito) {
                System.out.println("\n[EXITO] El estado del estudiante ha sido actualizado en el sistema.");
            }
        } catch (OperacionUsuarioException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }
}