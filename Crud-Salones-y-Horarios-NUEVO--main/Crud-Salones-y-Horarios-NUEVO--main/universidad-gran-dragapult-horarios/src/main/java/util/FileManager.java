package util;

import model.Salon;
import model.Horario;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String ARCHIVO_SALONES = "salones.dat";
    private static final String ARCHIVO_HORARIOS = "horarios.dat";

    // Métodos para Salones
    public static void guardarSalones(List<Salon> salones) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ARCHIVO_SALONES))) {
            oos.writeObject(salones);
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar salones: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Salon> cargarSalones() {
        File archivo = new File(ARCHIVO_SALONES);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(ARCHIVO_SALONES))) {
            return (List<Salon>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Error al cargar salones: " + e.getMessage(), e);
        }
    }

    // Métodos para Horarios
    public static void guardarHorarios(List<Horario> horarios) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ARCHIVO_HORARIOS))) {
            oos.writeObject(horarios);
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar horarios: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Horario> cargarHorarios() {
        File archivo = new File(ARCHIVO_HORARIOS);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(ARCHIVO_HORARIOS))) {
            return (List<Horario>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Error al cargar horarios: " + e.getMessage(), e);
        }
    }
}