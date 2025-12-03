package model;

import java.io.Serializable;

public class Salon implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private int capacidad;
    private String tipo;        // Teoría / Laboratorio / Computación
    private Utileria utileria;
    private String flujoAire;   // "Ventilador" o "Aire acondicionado"

    public Salon() {
    }

    public Salon(int id, String nombre, int capacidad, String tipo, Utileria utileria, String flujoAire) {
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.tipo = tipo;
        this.utileria = utileria;
        this.flujoAire = flujoAire;
    }

    // ================== GETTERS / SETTERS ==================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Utileria getUtileria() {
        return utileria;
    }

    public void setUtileria(Utileria utileria) {
        this.utileria = utileria;
    }

    public String getFlujoAire() {
        return flujoAire;
    }

    public void setFlujoAire(String flujoAire) {
        this.flujoAire = flujoAire;
    }

    @Override
    public String toString() {
        String util = (utileria != null)
                ? utileria.getNombre() + " (" + utileria.getCantidad() + ")"
                : "Sin utilería";

        String flujo = (flujoAire != null && !flujoAire.isBlank())
                ? flujoAire
                : "Sin especificar";

        return nombre + " - " + tipo + " - " + capacidad + " estudiantes - " + flujo + " - " + util;
    }
}
