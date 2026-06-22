package sistema_cursos_universitarios.matriculacion;

import sistema_cursos_universitarios.usuarios.Estudiante;
import sistema_cursos_universitarios.usuarios.GestorUsuarios;
import sistema_cursos_universitarios.usuarios.Rol;
import sistema_cursos_universitarios.planificacion.Materia;
import sistema_cursos_universitarios.planificacion.Paralelo;
import sistema_cursos_universitarios.planificacion.GestorPlanificacion;
import sistema_cursos_universitarios.planificacion.Horario;

import java.util.ArrayList;

// Controlador maestro que administra las validaciones rigurosas y autoriza las nuevas inscripciones.
public class GestorMatriculacion {
    private ArrayList<Inscripcion> listaInscripciones;
    private ArrayList<HistorialAcademico> listaHistoriales;

    // COnstructor
    public GestorMatriculacion() {
        this.listaInscripciones = new ArrayList<>();
        this.listaHistoriales = new ArrayList<>();
    }

    // Instancia datos para simular materias ya aprobadas o intentos agotados.
    public void cargarHistorialesPrueba(GestorUsuarios gestorUsuarios, GestorPlanificacion gestorPlanificacion) {
        try {
            // Obtenemos un estudiante y una materia de prueba
            Estudiante estudiantePrueba = (Estudiante) gestorUsuarios.autenticarUsuario("20260001", Rol.ESTUDIANTE);
            Materia fundProg = gestorPlanificacion.buscarMateria("COMP101");
            Materia algLin = gestorPlanificacion.buscarMateria("MAT101");

            if (estudiantePrueba != null && fundProg != null && algLin != null) {
                HistorialAcademico historial = new HistorialAcademico(estudiantePrueba);
                
                // Simulamos que ya aprobó Fundamentos de Programación y Álgebra Lineal en ciclos pasados
                historial.agregarRegistro(new RegistroAcademico(fundProg, 8.5));
                historial.agregarRegistro(new RegistroAcademico(algLin, 7.2));
                
                listaHistoriales.add(historial);
            }
        } catch (Exception e) {
            System.err.println("Error al cargar historiales de prueba: " + e.getMessage());
        }
    }

    //Retorna solo las matrículas actuales de un alumno específico.
    private ArrayList<Inscripcion> obtenerInscripcionesEstudiante(Estudiante e) {
        ArrayList<Inscripcion> filtradas = new ArrayList<>();
        for (Inscripcion ins : listaInscripciones) {
            if (ins.getEstudiante().equals(e)) {
                filtradas.add(ins);
            }
        }
        return filtradas;
    }

    // Suma los créditos de los paralelos inscritos por el estudiante en el periodo actual.
    private int calcularCreditosActuales(Estudiante e) {
        int creditos = 0;
        for (Inscripcion ins : obtenerInscripcionesEstudiante(e)) {
            creditos += ins.getParalelo().getMateria().getCreditosTotales();
        }
        return creditos;
    }

    // Compara los múltiples horarios del paralelo nuevo contra todos los horarios de las inscripciones actuales.
    private boolean verificarCruceHorario(Estudiante e, Paralelo nuevoParalelo) {
        ArrayList<Inscripcion> actuales = obtenerInscripcionesEstudiante(e);
        
        for (Inscripcion ins : actuales) {
            for (Horario horarioExistente : ins.getParalelo().getHorarios()) {
                for (Horario horarioNuevo : nuevoParalelo.getHorarios()) {
                    if (horarioExistente.equals(horarioNuevo)) {
                        return true; // Cruce detectado
                    }
                }
            }
        }
        return false;
    }

    //Cuenta las ocurrencias de un paralelo en la lista general para controlar cupos.
    private int contarInscritos(Paralelo p) {
        int count = 0;
        for (Inscripcion ins : listaInscripciones) {
            if (ins.getParalelo().equals(p)) {
                count++;
            }
        }
        return count;
    }

    // Localiza el kardex del alumno.
    private HistorialAcademico buscarHistorial(Estudiante e) {
        for (HistorialAcademico hist : listaHistoriales) {
            if (hist.getEstudiante().equals(e)) {
                return hist;
            }
        }
        return null;
    }

    // Verifica secuencialmente todas las reglas de negocio antes de autorizar la matrícula.
    public ResultadoMatricula procesarMatricula(Estudiante e, Paralelo p) {
        if (e == null || p == null) {
            throw new IllegalArgumentException("El estudiante y el paralelo no pueden ser nulos.");
        }

        // Regla 1: Estudiante Activo
        if (!e.isActivo()) {
            return ResultadoMatricula.ERROR_ESTUDIANTE_INACTIVO;
        }

        // Regla 2: Cupos disponibles
        if (contarInscritos(p) >= p.getCupoMaximo()) {
            return ResultadoMatricula.ERROR_SIN_CUPOS;
        }

        // Regla 3: Cruce de horarios del alumno
        if (verificarCruceHorario(e, p)) {
            return ResultadoMatricula.ERROR_CRUCE_HORARIO;
        }

        // Regla 4: Límite de Créditos (Máximo 15)
        int creditosProyectados = calcularCreditosActuales(e) + p.getMateria().getCreditosTotales();
        if (creditosProyectados > 15) {
            return ResultadoMatricula.ERROR_LIMITE_CREDITOS;
        }

        // Evitar matricularse 2 veces en el mismo paralelo en el periodo actual
        Inscripcion nuevaInscripcion = new Inscripcion(e, p);
        if (listaInscripciones.contains(nuevaInscripcion)) {
            return ResultadoMatricula.ERROR_PRERREQUISITOS; // Reutilizando error o se podría lanzar excepción
        }

        HistorialAcademico historial = buscarHistorial(e);

        if (historial != null) {
            // Regla 5: Límite de Intentos (Máximo 3)
            if (historial.contarIntentos(p.getMateria()) >= 3) {
                return ResultadoMatricula.ERROR_LIMITE_INTENTOS;
            }

            // Regla 6: Prerrequisitos aprobados
            for (Materia prerrequisito : p.getMateria().getPrerrequisitos()) {
                if (!historial.tieneMateriaAprobada(prerrequisito)) {
                    return ResultadoMatricula.ERROR_PRERREQUISITOS;
                }
            }
        } else {
            // Si no tiene historial, solo puede tomar materias sin prerrequisitos
            if (!p.getMateria().getPrerrequisitos().isEmpty()) {
                return ResultadoMatricula.ERROR_PRERREQUISITOS;
            }
        }

        // Si pasa todas las validaciones, se procesa el registro exitosamente
        listaInscripciones.add(nuevaInscripcion);
        return ResultadoMatricula.EXITO;
    }

    // Proveedor de datos para el futuro Módulo de Evaluación.
    public ArrayList<Inscripcion> obtenerInscripcionesPorParalelo(Paralelo p) {
        ArrayList<Inscripcion> filtradas = new ArrayList<>();
        for (Inscripcion ins : listaInscripciones) {
            if (ins.getParalelo().equals(p)) {
                filtradas.add(ins);
            }
        }
        return filtradas;
    }

    public ArrayList<Inscripcion> getListaInscripciones() {
        return listaInscripciones;
    }
}