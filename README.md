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



classDiagram
    class Cliente {
        +String nombre
        +String email
        +registrar()
    }
    class Pedido {
        +int id
        +Date fecha
        +calcularTotal()
    }
    Cliente "1" --> "*" Pedido : hace
