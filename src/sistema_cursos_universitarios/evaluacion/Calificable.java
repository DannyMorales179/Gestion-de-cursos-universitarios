package sistema_cursos_universitarios.evaluacion;

public interface Calificable {
    // Las variables en una interfaz son constantes por defecto (public static final)
    double NOTA_MINIMA_APROBACION = 7.0;
    double NOTA_MAXIMA = 10.0;
    double NOTA_MINIMA = 0.0;

    // Contrato que obliga a las clases a implementar estos métodos
    double getNotaFinal();
    boolean isAprobado();
}