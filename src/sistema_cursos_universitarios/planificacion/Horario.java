package sistema_cursos_universitarios.planificacion;

import java.util.Objects;

public class Horario {
    private DiaSemana dia;
    private BloqueHorario bloque;

    // Constructor
    public Horario(DiaSemana dia, BloqueHorario bloque) {
        this.dia = dia;
        this.bloque = bloque;
    }

    // Getters y Setters
    public DiaSemana getDia() {
        return dia;
    }

    public void setDia(DiaSemana dia) {
        this.dia = dia;
    }

    public BloqueHorario getBloque() {
        return bloque;
    }

    public void setBloque(BloqueHorario bloque) {
        this.bloque = bloque;
    }

    // Sobreescrituras
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Horario horario = (Horario) obj;
        return dia == horario.dia && bloque == horario.bloque;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dia, bloque);
    }

    @Override
    public String toString() {
        return String.format("%s - %s", dia, bloque);
    }
}