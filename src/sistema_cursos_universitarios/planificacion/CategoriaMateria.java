package sistema_cursos_universitarios.planificacion;

public enum CategoriaMateria {
    FUERTE_PRINCIPAL(3),
    COMPARTIDA_EXTRA(2),
    COMPLEMENTARIA(1);

    private final int creditos;

    CategoriaMateria(int creditos) {
        this.creditos = creditos;
    }

    public int getCreditos() {
        return creditos;
    }
}