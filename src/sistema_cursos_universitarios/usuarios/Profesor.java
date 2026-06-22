package sistema_cursos_universitarios.usuarios;

public class Profesor extends Persona {
    private String especialidad;

    // Constructor
    public Profesor(String id, String nombre, String especialidad, String password) {
        super(id, nombre, password);
        this.especialidad = especialidad;
    }

    // Getters y Setters
    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    // Sobreescrituras
    @Override
    public Rol getRol() {
        return Rol.PROFESOR;
    }

    @Override
    public String toString() {
        return super.toString() + " | Rol: Profesor | Especialidad: " + especialidad;
    }
}