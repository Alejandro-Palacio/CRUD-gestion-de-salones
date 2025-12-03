package model;

import java.io.Serializable;

public class Horario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String dia;
    private String horaInicio;
    private String horaFin;
    private Salon salon;
    private Grupo grupo;
    private Materia materia;

    // NUEVO: cantidad de estudiantes de esa clase
    private int cantidadEstudiantes;

    // Constructor antiguo (compatibilidad)
    public Horario(int id, String dia, String horaInicio, String horaFin,
                   Salon salon, Grupo grupo, Materia materia) {
        this(id, dia, horaInicio, horaFin, salon, grupo, materia, 0);
    }

    // Constructor nuevo
    public Horario(int id, String dia, String horaInicio, String horaFin,
                   Salon salon, Grupo grupo, Materia materia, int cantidadEstudiantes) {
        this.id = id;
        this.dia = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.salon = salon;
        this.grupo = grupo;
        this.materia = materia;
        this.cantidadEstudiantes = cantidadEstudiantes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDia() {
        return dia;
    }

    public void setDia(String dia) {
        this.dia = dia;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public Salon getSalon() {
        return salon;
    }

    public void setSalon(Salon salon) {
        this.salon = salon;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    public Materia getMateria() {
        return materia;
    }

    public void setMateria(Materia materia) {
        this.materia = materia;
    }

    public int getCantidadEstudiantes() {
        return cantidadEstudiantes;
    }

    public void setCantidadEstudiantes(int cantidadEstudiantes) {
        this.cantidadEstudiantes = cantidadEstudiantes;
    }
}
