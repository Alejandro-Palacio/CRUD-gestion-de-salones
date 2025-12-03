package model;

import java.io.Serializable;

public class Materia implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private int horasSemanales;
    private String tipo;

    public Materia(String nombre, int horasSemanales, String tipo) {
        this.nombre = nombre;
        this.horasSemanales = horasSemanales;
        this.tipo = tipo;
    }

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getHorasSemanales() { return horasSemanales; }
    public void setHorasSemanales(int horasSemanales) { this.horasSemanales = horasSemanales; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return nombre + " (" + horasSemanales + " hrs, " + tipo + ")";
    }
}