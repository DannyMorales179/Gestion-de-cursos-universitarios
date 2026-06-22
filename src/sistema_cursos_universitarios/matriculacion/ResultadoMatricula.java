package sistema_cursos_universitarios.matriculacion;

//Enum que estandariza los motivos de rechazo o éxito al intentar una inscripción.
public enum ResultadoMatricula {
    EXITO,
    ERROR_ESTUDIANTE_INACTIVO,
    ERROR_SIN_CUPOS,
    ERROR_CRUCE_HORARIO,
    ERROR_PRERREQUISITOS,
    ERROR_LIMITE_INTENTOS,
    ERROR_LIMITE_CREDITOS
}