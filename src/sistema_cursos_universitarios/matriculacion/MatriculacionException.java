package sistema_cursos_universitarios.matriculacion;

// Excepción personalizada para manejar errores críticos del módulo de matriculación.
public class MatriculacionException extends Exception {
    public MatriculacionException(String mensaje) {
        super(mensaje);
    }
}