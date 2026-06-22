package sistema_cursos_universitarios;

import java.nio.charset.StandardCharsets;
import sistema_cursos_universitarios.usuarios.GestorUsuarios;
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.matriculacion.GestorMatriculacion;
import sistema_cursos_universitarios.evaluacion.GestorEvaluaciones;
import sistema_cursos_universitarios.reportes.GestorReportes;
import sistema_cursos_universitarios.menus.MenuPrincipal;

public class Sistema_Cursos_Universitarios {
    public static void main(String[] args) {
        // Configuración para la correcta visualización de caracteres especiales y tildes
        System.setOut(new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8));

        try {
            // 1. Instanciar la fachada y todos los gestores centrales del sistema (Una sola vez)
            GestorUsuarios gestorUsuarios = new GestorUsuarios();
            GestorPlanificacion gestorPlanificacion = new GestorPlanificacion();
            GestorMatriculacion gestorMatriculacion = new GestorMatriculacion();
            GestorEvaluaciones gestorEvaluaciones = new GestorEvaluaciones();
            GestorReportes gestorReportes = new GestorReportes(gestorUsuarios, gestorPlanificacion, gestorMatriculacion, gestorEvaluaciones);

            // 2. Carga automática de los datos de prueba mínimos (En orden de dependencia)
            gestorUsuarios.cargarDatosPrueba();
            gestorPlanificacion.cargarDatosPrueba(gestorUsuarios);
            gestorMatriculacion.cargarHistorialesPrueba(gestorUsuarios, gestorPlanificacion);
            gestorEvaluaciones.cargarDatosPrueba(gestorMatriculacion);

            // 3. Creación del Menú Principal del sistema
            MenuPrincipal menuPrincipal = new MenuPrincipal(gestorUsuarios, gestorPlanificacion, gestorMatriculacion, gestorEvaluaciones, gestorReportes);

            // 4. Iniciar la aplicación
            menuPrincipal.iniciar();

        } catch (Exception e) {
            // Bloque global para evitar caídas bruscas del sistema por excepciones no controladas
            System.err.println("\n[ERROR CRÍTICO DEL SISTEMA] Ha ocurrido un fallo inesperado.");
            System.err.println("Detalle: " + e.getMessage());
            e.printStackTrace();
        }
    }
}