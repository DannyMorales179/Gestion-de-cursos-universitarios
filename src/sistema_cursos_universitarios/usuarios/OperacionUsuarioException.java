package sistema_cursos_universitarios.usuarios;

// Excepción personalizada para manejar validaciones de negocio del módulo de usuarios.
 
public class OperacionUsuarioException extends Exception {
    public OperacionUsuarioException(String mensaje) {
        super(mensaje);
    }
}