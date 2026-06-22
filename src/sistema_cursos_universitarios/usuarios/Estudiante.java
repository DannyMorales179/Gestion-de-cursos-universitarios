package sistema_cursos_universitarios.usuarios;

public class Estudiante extends Persona {
    private String carrera;
    private boolean estadoActivo;

    // Sobrecarga 1: Constructor que inicializa el estado en true por defecto
    public Estudiante(String id, String nombre, String carrera, String password) {
        super(id, nombre, password);
        this.carrera = carrera;
        this.estadoActivo = true; 
    }

    // Sobrecarga 2: Constructor con todos los parámetros
    public Estudiante(String id, String nombre, String carrera, String password, boolean estadoActivo) {
        super(id, nombre, password);
        this.carrera = carrera;
        this.estadoActivo = estadoActivo;
    }

    // Getters y Setters
    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public boolean isActivo() {
        return estadoActivo;
    }

    public void setActivo(boolean estadoActivo) {
        this.estadoActivo = estadoActivo;
    }

    // Sobreescrituras
    @Override
    public Rol getRol() {
        return Rol.ESTUDIANTE;
    }

    @Override
    public String toString() {
        String estado = estadoActivo ? "Activo" : "Inactivo";
        return super.toString() + " | Rol: Estudiante | Carrera: " + carrera + " | Estado: " + estado;
    }
}