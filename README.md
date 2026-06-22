# Sistema de Gestión de Cursos Universitarios

## Descripción del Proyecto
Este proyecto es una aplicación de consola desarrollada en Java que simula un sistema integral de gestión académica. Aplica los principios fundamentales de la Programación Orientada a Objetos (POO) tales como encapsulamiento, herencia, polimorfismo e interfaces. 

El sistema permite gestionar tres perfiles principales de usuarios (Administradores, Profesores y Estudiantes) mediante menús interactivos, manejando la planificación de la oferta académica, validación de prerrequisitos, control de cupos, registro de matriculación, asentamiento de calificaciones y generación de reportes y estadísticas académicas.

## Tecnologías Utilizadas
* **Lenguaje:** Java (Compatible con JDK 17 o superior)
* **Paradigma:** Programación Orientada a Objetos (POO)
* **Arquitectura:** Basada en Controladores (Gestores), Modelos de Datos (Entidades) y Vistas (Menús en consola).
* **Estructura de Datos:** Colecciones dinámicas (`ArrayList`).

## Estructura del Proyecto
El código fuente está modularizado en los siguientes paquetes principales:
* `usuarios`: Jerarquía de `Persona` y control de roles y accesos.
* `planificacion`: Gestión de materias, horarios y paralelos.
* `matriculacion`: Validaciones de reglas de negocio para la inscripción.
* `evaluacion`: Registro de notas mediante la interfaz `Calificable`.
* `reportes`: DTOs y lógica para métricas académicas (Kardex, rendimientos).
* `menus`: Interfaces interactivas por consola para cada rol.

## Instrucciones de Ejecución
1. Clonar este repositorio en su máquina local.
2. Importar el proyecto en su IDE de preferencia (IntelliJ IDEA, Eclipse, NetBeans) asegurando que el nivel del compilador (Language Level) esté configurado en **Java 17** o superior.
3. El proyecto no requiere dependencias externas ni conexión a bases de datos (persistencia en memoria durante la ejecución).
4. Localizar la clase principal `Sistema_Cursos_Universitarios.java` ubicada en el paquete raíz y ejecutar su método `main`.
5. El sistema cargará automáticamente datos de prueba iniciales para facilitar la navegación y evaluación. Utilice las credenciales predefinidas o registre nuevos usuarios desde el panel del administrador.

Diagrama UML

```mermaid
classDiagram

    %% ==========================================
    %% Interfaces y Enums
    %% ==========================================
    class Calificable {
        <<interface>>
        +double NOTA_MINIMA_APROBACION$
        +double NOTA_MAXIMA$
        +double NOTA_MINIMA$
        +getNotaFinal() double
        +isAprobado() boolean
    }

    class Rol {
        <<enumeration>>
        ADMINISTRADOR
        PROFESOR
        ESTUDIANTE
    }

    class CategoriaMateria {
        <<enumeration>>
        FUERTE_PRINCIPAL
        COMPARTIDA_EXTRA
        COMPLEMENTARIA
        +getCreditos() int
    }

    class DiaSemana {
        <<enumeration>>
        LUNES
        MARTES
        MIERCOLES
        JUEVES
        VIERNES
    }

    class BloqueHorario {
        <<enumeration>>
        BLOQUE_1
        BLOQUE_2
        BLOQUE_3
        BLOQUE_4
        BLOQUE_5
    }

    class ResultadoMatricula {
        <<enumeration>>
        EXITO
        ERROR_ESTUDIANTE_INACTIVO
        ERROR_SIN_CUPOS
        ERROR_CRUCE_HORARIO
        ERROR_PRERREQUISITOS
        ERROR_LIMITE_INTENTOS
        ERROR_LIMITE_CREDITOS
    }

    %% ==========================================
    %% sistema_cursos_universitarios.usuarios
    %% ==========================================
    class Persona {
        <<abstract>>
        -String id
        -String nombre
        -String password
        -Rol rol
        +Persona(id, nombre, password, rol)
        +getId() String
        +getNombre() String
        +getPassword() String
        +getRol() Rol
        +validarPassword(String) boolean
    }

    class Administrador {
        +Administrador(id, nombre, password)
    }

    class Profesor {
        -String especialidad
        +Profesor(id, nombre, especialidad, password)
        +getEspecialidad() String
    }

    class Estudiante {
        -String carrera
        -boolean estadoActivo
        +Estudiante(id, nombre, carrera, password)
        +getCarrera() String
        +isActivo() boolean
        +setActivo(boolean)
    }

    Persona <|-- Administrador
    Persona <|-- Profesor
    Persona <|-- Estudiante

    %% ==========================================
    %% sistema_cursos_universitarios.planificacion
    %% ==========================================
    class Materia {
        -String codigo
        -String nombre
        -CategoriaMateria categoria
        -List~Materia~ prerrequisitos
        +getCreditosTotales() int
        +agregarPrerrequisito(Materia)
    }

    class Horario {
        -DiaSemana dia
        -BloqueHorario bloque
    }

    class Paralelo {
        -int numero
        -Materia materia
        -int cupoMaximo
        -String aula
        -List~Horario~ horarios
        -Profesor profesorAsignado
        +setProfesorAsignado(Profesor)
    }

    Paralelo --> Materia : pertenece a
    Paralelo --> Profesor : impartido por
    Paralelo *-- Horario : se dicta en

    %% ==========================================
    %% sistema_cursos_universitarios.matriculacion
    %% ==========================================
    class Inscripcion {
        -Estudiante estudiante
        -Paralelo paralelo
    }

    class RegistroAcademico {
        -Materia materia
        -double notaFinal
    }

    class HistorialAcademico {
        -Estudiante estudiante
        -List~RegistroAcademico~ registrosPasados
        +calcularPromedioHistorico() double
        +tieneMateriaAprobada(Materia) boolean
        +contarIntentos(Materia) int
    }

    Inscripcion --> Estudiante
    Inscripcion --> Paralelo
    HistorialAcademico --> Estudiante
    HistorialAcademico *-- RegistroAcademico
    RegistroAcademico ..|> Calificable

    %% ==========================================
    %% sistema_cursos_universitarios.evaluacion
    %% ==========================================
    class Evaluacion {
        -Inscripcion inscripcion
        -double notaFinal
        +setNotaFinal(double)
    }

    Evaluacion --> Inscripcion
    Evaluacion ..|> Calificable

    %% ==========================================
    %% sistema_cursos_universitarios.reportes
    %% ==========================================
    class ResumenRendimientoCurso {
        <<DTO>>
        -Paralelo paralelo
        -int totalInscritos
        -double promedioGeneral
        -int totalAprobados
        -int totalReprobados
        -Estudiante mejorEstudiante
        -double notaMaxima
        -List~Estudiante~ listaAprobados
        -List~Estudiante~ listaReprobados
    }

    ResumenRendimientoCurso --> Paralelo
    ResumenRendimientoCurso --> Estudiante

    %% ==========================================
    %% Capa Controladora (Gestores)
    %% ==========================================
    class GestorUsuarios {
        -List~Persona~ listaUsuarios
        +registrarUsuario(Persona)
        +buscarUsuarioPorIdYRol(String, Rol) Persona
        +autenticarUsuarioContraseña(String, String, Rol) Persona
        +cambiarEstadoEstudiante(String, boolean) boolean
        +getListaUsuarios() List~Persona~
    }

    class GestorPlanificacion {
        -List~Materia~ listaMaterias
        -List~Paralelo~ listaParalelos
        +registrarMateria(Materia)
        +abrirParalelo(Paralelo)
        +asignarProfesorAParalelo(String, int, Profesor)
        +buscarParalelo(String, int) Paralelo
    }

    class GestorMatriculacion {
        -List~Inscripcion~ listaInscripciones
        -List~HistorialAcademico~ listaHistoriales
        +procesarMatricula(Estudiante, Paralelo) ResultadoMatricula
        +obtenerInscripcionesPorParalelo(Paralelo) List~Inscripcion~
    }

    class GestorEvaluaciones {
        -List~Evaluacion~ listaEvaluaciones
        +registrarCalificacion(Inscripcion, double)
        +modificarCalificacion(Inscripcion, double)
        +obtenerEvaluacionesPorParalelo(Paralelo) List~Evaluacion~
    }

    class GestorReportes {
        -GestorUsuarios gestorUsuarios
        -GestorPlanificacion gestorPlanificacion
        -GestorMatriculacion gestorMatriculacion
        -GestorEvaluaciones gestorEvaluaciones
        +generarResumenRendimiento(Paralelo) ResumenRendimientoCurso
        +generarReporteInscritos(Paralelo) String
        +generarKardex(String) String
        +buscarCursoMasConcurrido() Paralelo
    }

    GestorReportes --> GestorUsuarios : inyecta
    GestorReportes --> GestorPlanificacion : inyecta
    GestorReportes --> GestorMatriculacion : inyecta
    GestorReportes --> GestorEvaluaciones : inyecta

```
