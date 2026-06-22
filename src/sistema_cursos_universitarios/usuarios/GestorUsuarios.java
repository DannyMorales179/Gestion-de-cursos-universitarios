package sistema_cursos_universitarios.usuarios;

import java.util.ArrayList;

public class GestorUsuarios {
    private ArrayList<Persona> listaUsuarios;

    // Constructor
    public GestorUsuarios() {
        this.listaUsuarios = new ArrayList<>();
    }

    // Inicializa la colección con los datos de prueba requeridos (RNF06).
    public void cargarDatosPrueba() {
        // Carga de Administrador
        listaUsuarios.add(new Administrador("ADM001", "Dra. Elena Cárdenas", "admin1"));

        // Carga de Profesores (Mínimo 5)
        listaUsuarios.add(new Profesor("PRO001", "Ing. Roberto Mendoza", "Ciencias de la Computación", "profesor1"));
        listaUsuarios.add(new Profesor("PRO002", "Ing. Patricia Torres", "Mecatrónica", "profesor2"));
        listaUsuarios.add(new Profesor("PRO003", "Mat. Luis Andrade", "Materias Compartidas", "profesor3"));
        listaUsuarios.add(new Profesor("PRO004", "Ing. Carmen Silva", "Ciencias de la Computación", "profesor4"));
        listaUsuarios.add(new Profesor("PRO005", "Msc. Jorge Ruiz", "Mecatrónica", "profesor5"));

        // Carga de Estudiantes
        listaUsuarios.add(new Estudiante("20260001", "Danilo Matute", "Mecatrónica y Ciencias de la Computación", "estudiante1"));
        listaUsuarios.add(new Estudiante("20260002", "Andrea Gómez", "Ciencias de la Computación", "estudiante2"));
        listaUsuarios.add(new Estudiante("20260003", "Mateo Cevallos", "Mecatrónica", "estudiante3"));
        listaUsuarios.add(new Estudiante("20260004", "Sofía Paredes", "Ciencias de la Computación", "estudiante4"));
        listaUsuarios.add(new Estudiante("20260005", "Javier López", "Mecatrónica", "estudiante5"));
    }

    // Permite registrar un nuevo usuario validando que el ID no exista previamente.
    public void registrarUsuario(Persona nuevoUsuario) throws OperacionUsuarioException {
        if (buscarUsuario(nuevoUsuario.getId()) != null) {
            throw new OperacionUsuarioException("Operación fallida: El ID " + nuevoUsuario.getId() + " ya se encuentra registrado en el sistema.");
        }
        listaUsuarios.add(nuevoUsuario);
    }
    
    // Devuelve la lista completa de usuarios para generar reportes o vistas.
    public ArrayList<Persona> getListaUsuarios() {
        return listaUsuarios;
    }
    
    //Busca de forma genérica a cualquier usuario dentro de la colección.
    private Persona buscarUsuario(String id) {
        for (Persona persona : listaUsuarios) {
            if (persona.getId().equalsIgnoreCase(id)) {
                return persona;
            }
        }
        return null; // Retorna null si no lo encuentra
    }

    // Valida la existencia del usuario y que su tipo coincida con el rol esperado (RF01).
    public Persona autenticarUsuario(String id, Rol rolEsperado) throws OperacionUsuarioException {
        Persona usuario = buscarUsuario(id);
        
        if (usuario == null) {
            throw new OperacionUsuarioException("Error de autenticación: El ID ingresado no existe en el sistema.");
        }
        
        if (usuario.getRol() != rolEsperado) {
            throw new OperacionUsuarioException("Error de autenticación: El usuario existe, pero no corresponde al rol de " + rolEsperado + ".");
        }
        
        return usuario;
    }
    
    // Valida la existencia del usuario y que su tipo coincida con el rol esperado y contraseña esperada.
    public Persona autenticarUsuario(String id, String password, Rol rolEsperado) throws OperacionUsuarioException {
        Persona usuario = buscarUsuario(id);
        
        if (usuario == null) {
            throw new OperacionUsuarioException("Error de autenticación: El ID ingresado no existe en el sistema.");
        }
        
        if (usuario.getRol() != rolEsperado) {
            throw new OperacionUsuarioException("Error de autenticación: El usuario existe, pero no corresponde al rol de " + rolEsperado + ".");
        }
        if (!usuario.validarPassword(password)) {
            throw new OperacionUsuarioException("Contraseña incorrecta.");
        }
        
        return usuario;
    }

    //Aplica la regla de negocio para alterar el estado operativo de un estudiante (RF02).
    public boolean cambiarEstadoEstudiante(String idEstudiante, boolean nuevoEstado) throws OperacionUsuarioException {
        Persona usuario = buscarUsuario(idEstudiante);
        
        if (usuario == null) {
            throw new OperacionUsuarioException("Operación fallida: No se encontró ningún usuario con el ID especificado.");
        }
        
        if (!(usuario instanceof Estudiante)) {
            throw new OperacionUsuarioException("Operación fallida: El ID proporcionado no pertenece a un Estudiante.");
        }
        
        // Downcasting seguro gracias a la validación previa con instanceof
        Estudiante estudiante = (Estudiante) usuario;
        estudiante.setActivo(nuevoEstado);
        
        return true;
    }
}