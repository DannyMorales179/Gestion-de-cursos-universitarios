package sistema_cursos_universitarios.planificacion;

import sistema_cursos_universitarios.usuarios.GestorUsuarios;
import sistema_cursos_universitarios.usuarios.Profesor;
import sistema_cursos_universitarios.usuarios.Rol;
import sistema_cursos_universitarios.usuarios.OperacionUsuarioException;

import java.util.ArrayList;

public class GestorPlanificacion {
    private ArrayList<Materia> listaMaterias;
    private ArrayList<Paralelo> listaParalelos;

    public GestorPlanificacion() {
        this.listaMaterias = new ArrayList<>();
        this.listaParalelos = new ArrayList<>();
    }

    public void cargarDatosPrueba(GestorUsuarios gestorUsuarios) {
        try {
            // Creación de 8 materias
            Materia fundProg = new Materia("COMP101", "Fundamentos de Programación", CategoriaMateria.FUERTE_PRINCIPAL);
            Materia poo = new Materia("COMP102", "Programación Orientada a Objetos", CategoriaMateria.FUERTE_PRINCIPAL);
            Materia sisDig = new Materia("ELEC201", "Sistemas Digitales", CategoriaMateria.FUERTE_PRINCIPAL);
            Materia metNum = new Materia("MAT301", "Métodos Numéricos", CategoriaMateria.COMPARTIDA_EXTRA);
            Materia algLin = new Materia("MAT101", "Álgebra Lineal", CategoriaMateria.COMPARTIDA_EXTRA);
            Materia fisica = new Materia("FIS101", "Física I", CategoriaMateria.COMPARTIDA_EXTRA);
            Materia comEsc = new Materia("HUM101", "Comunicación Escrita", CategoriaMateria.COMPLEMENTARIA);
            Materia empren = new Materia("ADM201", "Emprendimiento", CategoriaMateria.COMPLEMENTARIA);

            poo.agregarPrerrequisito(fundProg);
            sisDig.agregarPrerrequisito(fundProg);
            metNum.agregarPrerrequisito(algLin);
            metNum.agregarPrerrequisito(fundProg);

            registrarMateria(fundProg);
            registrarMateria(poo);
            registrarMateria(sisDig);
            registrarMateria(metNum);
            registrarMateria(algLin);
            registrarMateria(fisica);
            registrarMateria(comEsc);
            registrarMateria(empren);

            Profesor profMendoza = (Profesor) gestorUsuarios.autenticarUsuario("PRO001", Rol.PROFESOR);
            Profesor profTorres = (Profesor) gestorUsuarios.autenticarUsuario("PRO002", Rol.PROFESOR);
            Profesor profAndrade = (Profesor) gestorUsuarios.autenticarUsuario("PRO003", Rol.PROFESOR);

            // 1. POO: Tiene 2 días a la semana (Lunes y Miércoles)
            ArrayList<Horario> horariosPOO = new ArrayList<>();
            horariosPOO.add(new Horario(DiaSemana.LUNES, BloqueHorario.BLOQUE_1));
            horariosPOO.add(new Horario(DiaSemana.MIERCOLES, BloqueHorario.BLOQUE_1));
            abrirParalelo(new Paralelo(1, poo, 30, "AULA-101", horariosPOO, profMendoza));

            // 2. Sistemas Digitales: 1 solo día, pero doble bloque (Martes B1 y B2)
            ArrayList<Horario> horariosSisDig = new ArrayList<>();
            horariosSisDig.add(new Horario(DiaSemana.MARTES, BloqueHorario.BLOQUE_1));
            horariosSisDig.add(new Horario(DiaSemana.MARTES, BloqueHorario.BLOQUE_2));
            abrirParalelo(new Paralelo(1, sisDig, 25, "AULA-202", horariosSisDig, profTorres));

            // 3. Métodos Numéricos: 2 días distintos
            ArrayList<Horario> horariosMetNum1 = new ArrayList<>();
            horariosMetNum1.add(new Horario(DiaSemana.MARTES, BloqueHorario.BLOQUE_3));
            horariosMetNum1.add(new Horario(DiaSemana.JUEVES, BloqueHorario.BLOQUE_3));
            abrirParalelo(new Paralelo(1, metNum, 30, "AULA-105", horariosMetNum1, profAndrade));

        } catch (PlanificacionException | OperacionUsuarioException e) {
            System.err.println("Error al cargar datos de prueba en planificación: " + e.getMessage());
        }
    }

    public void registrarMateria(Materia nuevaMateria) throws PlanificacionException {
        if (buscarMateria(nuevaMateria.getCodigo()) != null) {
            throw new PlanificacionException("Error: Ya existe una materia registrada con el código " + nuevaMateria.getCodigo());
        }
        listaMaterias.add(nuevaMateria);
    }

    // Actualizado: Compara cada horario nuevo contra la lista de horarios existentes del profesor
    public boolean validarCruceHorarioProfesor(Profesor prof, ArrayList<Horario> nuevosHorarios) {
        if (prof == null) return false;
        
        for (Paralelo p : listaParalelos) {
            if (p.getProfesorAsignado() != null && p.getProfesorAsignado().equals(prof)) {
                for (Horario horarioExistente : p.getHorarios()) {
                    for (Horario horarioNuevo : nuevosHorarios) {
                        if (horarioExistente.equals(horarioNuevo)) {
                            return true; 
                        }
                    }
                }
            }
        }
        return false;
    }
    
    // Actualizado: Compara cada horario nuevo contra la lista de horarios de los paralelos en esa aula
    public boolean validarCruceHorarioAula(String aulaNueva, ArrayList<Horario> nuevosHorarios) {
        if (aulaNueva == null) return false;
        
        for (Paralelo p : listaParalelos) {
            if (p.getAula().equalsIgnoreCase(aulaNueva)) {
                for (Horario horarioExistente : p.getHorarios()) {
                    for (Horario horarioNuevo : nuevosHorarios) {
                        if (horarioExistente.equals(horarioNuevo)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean abrirParalelo(Paralelo nuevoParalelo) throws PlanificacionException {
        if (buscarParalelo(nuevoParalelo.getMateria().getCodigo(), nuevoParalelo.getNumero()) != null) {
            throw new PlanificacionException("Error: El Paralelo " + nuevoParalelo.getNumero() + 
                                             " ya existe para la materia " + nuevoParalelo.getMateria().getNombre());
        }

        if (validarCruceHorarioProfesor(nuevoParalelo.getProfesorAsignado(), nuevoParalelo.getHorarios())) {
            throw new PlanificacionException("Error: Cruce de horarios. El profesor " + 
                                             nuevoParalelo.getProfesorAsignado().getNombre() + 
                                             " ya tiene otra clase en uno de esos horarios.");
        }
        
        if (validarCruceHorarioAula(nuevoParalelo.getAula(), nuevoParalelo.getHorarios())) {
            throw new PlanificacionException("Error: Cruce de horarios. El aula " +
                                             nuevoParalelo.getAula() +
                                             " ya está ocupada en uno de esos horarios.");
        }

        listaParalelos.add(nuevoParalelo);
        return true;
    }
    
    public void asignarProfesorAParalelo(String codigoMateria, int numeroParalelo, Profesor profesor) throws PlanificacionException {
        Paralelo p = buscarParalelo(codigoMateria, numeroParalelo);
        if (p == null) {
            throw new PlanificacionException("El paralelo especificado no existe.");
        }
        p.setProfesorAsignado(profesor); // Asegúrate de tener el setter en Paralelo.java
    }

    public Materia buscarMateria(String codigo) {
        for (Materia m : listaMaterias) {
            if (m.getCodigo().equalsIgnoreCase(codigo)) {
                return m;
            }
        }
        return null;
    }

    public Paralelo buscarParalelo(String codigoMateria, int numeroParalelo) {
        for (Paralelo p : listaParalelos) {
            if (p.getMateria().getCodigo().equalsIgnoreCase(codigoMateria) && p.getNumero() == numeroParalelo) {
                return p;
            }
        }
        return null;
    }

    public ArrayList<Materia> getListaMaterias() {
        return listaMaterias;
    }

    public ArrayList<Paralelo> getListaParalelos() {
        return listaParalelos;
    }
}