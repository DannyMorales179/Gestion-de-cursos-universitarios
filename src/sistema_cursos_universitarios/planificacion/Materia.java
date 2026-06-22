package sistema_cursos_universitarios.planificacion;

import java.util.ArrayList;
import java.util.Objects;

public class Materia {
    private String codigo;
    private String nombre;
    private CategoriaMateria categoria;
    private ArrayList<Materia> prerrequisitos;

    // Constructor
    public Materia(String codigo, String nombre, CategoriaMateria categoria) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.prerrequisitos = new ArrayList<>();
    }

    // Getters y Setters
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public CategoriaMateria getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaMateria categoria) {
        this.categoria = categoria;
    }

    public ArrayList<Materia> getPrerrequisitos() {
        return prerrequisitos;
    }

    public void agregarPrerrequisito(Materia m) {
        if (m != null && !this.prerrequisitos.contains(m)) {
            this.prerrequisitos.add(m);
        }
    }

    public int getCreditosTotales() {
        return categoria.getCreditos();
    }

    // Sobreescrituras
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Materia materia = (Materia) obj;
        return Objects.equals(codigo, materia.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Créditos: %d", codigo, nombre, getCreditosTotales());
    }
}