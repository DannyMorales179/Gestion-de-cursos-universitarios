package sistema_cursos_universitarios.usuarios;

import java.util.Objects;

public abstract class Persona {
    private String id;
    private String nombre;
    private String password;

    public Persona(String id, String nombre, String password) {
        this.id = id;
        this.nombre = nombre;
        this.password = password;
    }

    // Getters y Setters (ya que es private)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Método abstracto que obliga a las clases hijas a definir su rol
    public abstract Rol getRol();

    public boolean validarPassword(String password) {
        return this.password.equals(password);
    }
    
    
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Persona persona = (Persona) obj;
        return Objects.equals(id, persona.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Nombre: %s", id, nombre);
    }
}