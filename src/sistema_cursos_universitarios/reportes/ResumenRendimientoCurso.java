package sistema_cursos_universitarios.reportes;

import sistema_cursos_universitarios.planificacion.Paralelo;
import sistema_cursos_universitarios.usuarios.Estudiante;
import java.util.ArrayList;
import java.util.Objects;

// Objeto de Transferencia de Datos (DTO) inmutable actualizado para incluir listas y totales.
public class ResumenRendimientoCurso {
    private Paralelo paralelo;
    private int totalInscritos;
    private double promedioGeneral;
    private int totalAprobados;
    private int totalReprobados;
    private Estudiante mejorEstudiante;
    private double notaMaxima;
    private ArrayList<Estudiante> listaAprobados;
    private ArrayList<Estudiante> listaReprobados;

    // Constructor actualizado
    public ResumenRendimientoCurso(Paralelo paralelo, int totalInscritos, double promedioGeneral,
                                   int totalAprobados, int totalReprobados, Estudiante mejorEstudiante,
                                   double notaMaxima, ArrayList<Estudiante> listaAprobados,
                                   ArrayList<Estudiante> listaReprobados) {
        this.paralelo = paralelo;
        this.totalInscritos = totalInscritos;
        this.promedioGeneral = promedioGeneral;
        this.totalAprobados = totalAprobados;
        this.totalReprobados = totalReprobados;
        this.mejorEstudiante = mejorEstudiante;
        this.notaMaxima = notaMaxima;
        this.listaAprobados = listaAprobados;
        this.listaReprobados = listaReprobados;
    }

    // Getters
    public Paralelo getParalelo() { return paralelo; }
    public int getTotalInscritos() { return totalInscritos; }
    public double getPromedioGeneral() { return promedioGeneral; }
    public int getTotalAprobados() { return totalAprobados; }
    public int getTotalReprobados() { return totalReprobados; }
    public Estudiante getMejorEstudiante() { return mejorEstudiante; }
    public double getNotaMaxima() { return notaMaxima; }
    public ArrayList<Estudiante> getListaAprobados() { return listaAprobados; }
    public ArrayList<Estudiante> getListaReprobados() { return listaReprobados; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ResumenRendimientoCurso that = (ResumenRendimientoCurso) obj;
        return Objects.equals(paralelo, that.paralelo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paralelo);
    }

    @Override
    public String toString() {
        String nombreMejor = (mejorEstudiante != null) ? mejorEstudiante.getNombre() : "N/A";
        String notaMaxStr = (notaMaxima >= 0) ? String.format("%.2f", notaMaxima) : "N/A";

        StringBuilder sb = new StringBuilder();
        sb.append("--- RESUMEN DE RENDIMIENTO ---\n");
        sb.append(String.format("Materia: %s | Paralelo: %d\n", paralelo.getMateria().getNombre(), paralelo.getNumero()));
        sb.append(String.format("Total Inscritos: %d / %d cupos\n", totalInscritos, paralelo.getCupoMaximo()));
        sb.append(String.format("Promedio General: %.2f\n", promedioGeneral));
        
        sb.append(String.format("\nTotal Aprobados: %d\n", totalAprobados));
        if (!listaAprobados.isEmpty()) {
            for (Estudiante e : listaAprobados) {
                sb.append("   [+] ").append(e.getNombre()).append(" (ID: ").append(e.getId()).append(")\n");
            }
        }

        sb.append(String.format("\nTotal Reprobados: %d\n", totalReprobados));
        if (!listaReprobados.isEmpty()) {
            for (Estudiante e : listaReprobados) {
                sb.append("   [-] ").append(e.getNombre()).append(" (ID: ").append(e.getId()).append(")\n");
            }
        }

        sb.append(String.format("\nMejor Estudiante: %s (Nota: %s)", nombreMejor, notaMaxStr));

        return sb.toString();
    }
}