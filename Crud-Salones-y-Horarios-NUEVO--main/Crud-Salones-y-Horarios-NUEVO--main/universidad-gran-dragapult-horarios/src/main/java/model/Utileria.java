package model;

import java.io.Serializable;

public class Utileria implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;   // Ej: "Computadores"
    private int cantidad;    // Ej: 25

    public Utileria(String nombre, int cantidad) {
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    @Override
    public String toString() {
        return nombre + " (" + cantidad + ")";
    }
}
