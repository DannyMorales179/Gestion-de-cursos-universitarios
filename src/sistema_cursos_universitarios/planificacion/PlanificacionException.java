package sistema_cursos_universitarios.planificacion;

//Excepción personalizada para manejar validaciones de negocio del módulo de planificación.
public class PlanificacionException extends Exception {
    public PlanificacionException(String mensaje) {
        super(mensaje);
    }
}