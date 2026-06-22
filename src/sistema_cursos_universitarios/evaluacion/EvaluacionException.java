package sistema_cursos_universitarios.evaluacion;

// Excepción personalizada para manejar validaciones de negocio del módulo de evaluación.
public class EvaluacionException extends Exception {
    public EvaluacionException(String mensaje) {
        super(mensaje);
    }
}