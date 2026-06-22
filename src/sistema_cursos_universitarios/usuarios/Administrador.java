package sistema_cursos_universitarios.usuarios;

public class Administrador extends Persona {

    // Constructor
    public Administrador(String id, String nombre, String password) {
        super(id, nombre, password);
    }

    // Sobreescrituras
    @Override
    public Rol getRol() {
        return Rol.ADMINISTRADOR;
    }

    @Override
    public String toString() {
        return super.toString() + " | Rol: Administrador";
    }
}