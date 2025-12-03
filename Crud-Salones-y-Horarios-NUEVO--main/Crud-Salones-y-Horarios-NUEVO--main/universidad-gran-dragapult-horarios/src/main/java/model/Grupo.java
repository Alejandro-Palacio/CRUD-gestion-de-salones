package model;

import java.io.Serializable;
import java.util.List;

public class Grupo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private List<Materia> materias;

    public Grupo(String nombre, List<Materia> materias) {
        this.nombre = nombre;
        this.materias = materias;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public List<Materia> getMaterias() { return materias; }
    public void setMaterias(List<Materia> materias) { this.materias = materias; }

    @Override
    public String toString() {
        return nombre;
    }
}