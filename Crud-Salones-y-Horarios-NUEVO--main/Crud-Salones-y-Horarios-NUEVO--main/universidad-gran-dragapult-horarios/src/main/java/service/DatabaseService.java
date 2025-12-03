package service;

import model.*;
import util.FileManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DatabaseService {
    private static DatabaseService instance;
    private List<Usuario> usuarios;
    private List<Salon> salones;
    private List<Grupo> grupos;
    private List<Horario> horarios;
    private int horarioIdCounter = 1;
    private int salonIdCounter = 1;

    // Listeners para notificar cambios de salones (para controllers)
    private final List<Runnable> salonChangeListeners = new ArrayList<>();

    private DatabaseService() {
        salones = new ArrayList<>();
        horarios = new ArrayList<>();
        cargarDatosPersistentes();
        inicializarDatos();
    }

    public static DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    private void cargarDatosPersistentes() {
        try {
            this.salones = FileManager.cargarSalones();
            this.horarios = FileManager.cargarHorarios();

            if (this.salones == null) this.salones = new ArrayList<>();
            if (this.horarios == null) this.horarios = new ArrayList<>();

            if (salones.isEmpty()) {
                inicializarSalonesPorDefecto();
            }

            if (!salones.isEmpty()) {
                salonIdCounter = salones.stream().mapToInt(Salon::getId).max().orElse(0) + 1;
            }
            if (!horarios.isEmpty()) {
                horarioIdCounter = horarios.stream().mapToInt(Horario::getId).max().orElse(0) + 1;
            }

            System.out.println("Datos cargados: " + salones.size() + " salones, " + horarios.size() + " horarios");

        } catch (Exception e) {
            System.out.println("Error cargando datos persistentes, se usarán datos por defecto: " + e.getMessage());
            this.salones = new ArrayList<>();
            this.horarios = new ArrayList<>();
            inicializarSalonesPorDefecto();
        }
    }

    private void inicializarDatos() {
        usuarios = new ArrayList<>();
        usuarios.add(new Usuario("admin", "admin123", "ADMIN"));

        grupos = new ArrayList<>();
        inicializarGruposYMaterias();
    }

    private void inicializarSalonesPorDefecto() {
        salones = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {
            String nombre = "Salón " + i;
            int capacidad = 30 + (i * 2);
            String tipo;
            Utileria utileria;

            if (i <= 7) {
                tipo = "Teoría";
                utileria = new Utileria("Sillas acolchadas + Proyector", capacidad);
            } else if (i <= 9) {
                tipo = "Laboratorio";
                utileria = new Utileria("Mesas altas + Puestos de laboratorio", capacidad);
            } else {
                tipo = "Computación";
                utileria = new Utileria("Puestos de computador", capacidad);
            }

            // alternar flujo de aire por defecto
            String flujoAire = (i % 2 == 0) ? "Aire acondicionado" : "Ventilador";

            Salon salon = new Salon(i, nombre, capacidad, tipo, utileria, flujoAire);
            salones.add(salon);
        }

        salonIdCounter = salones.size() + 1;
        FileManager.guardarSalones(salones);
    }

    private void inicializarGruposYMaterias() {
        List<Materia> materiasIngSoftware = Arrays.asList(
                new Materia("Introducción a la Ingeniería", 4, "Teoría"),
                new Materia("Razonamiento Cuantitativo", 4, "Teoría"),
                new Materia("Física Mecánica", 5, "Teoría"),
                new Materia("Lectoescritura", 3, "Teoría"),
                new Materia("Fundamentos de Electrónica", 4, "Laboratorio")
        );
        grupos.add(new Grupo("Ingeniería de Software", materiasIngSoftware));

        List<Materia> materiasMedicina = Arrays.asList(
                new Materia("Anatomía", 6, "Teoría"),
                new Materia("Química", 5, "Laboratorio"),
                new Materia("Primeros Auxilios", 4, "Práctica"),
                new Materia("Histología", 4, "Teoría"),
                new Materia("Psicología Médica", 3, "Teoría")
        );
        grupos.add(new Grupo("Medicina", materiasMedicina));

        List<Materia> materiasDerecho = Arrays.asList(
                new Materia("Introducción al Derecho", 4, "Teoría"),
                new Materia("Derecho Civil", 5, "Teoría"),
                new Materia("Economía", 4, "Teoría"),
                new Materia("Sociología", 3, "Teoría"),
                new Materia("Teoría del derecho", 4, "Teoría")
        );
        grupos.add(new Grupo("Derecho", materiasDerecho));

        List<Materia> materiasPsicologia = Arrays.asList(
                new Materia("Introducción a la Psicología", 4, "Teoría"),
                new Materia("Psicología del Desarrollo", 4, "Teoría"),
                new Materia("Neurociencia", 5, "Laboratorio"),
                new Materia("Estadística", 4, "Teoría"),
                new Materia("Psicología Social", 3, "Teoría")
        );
        grupos.add(new Grupo("Psicología", materiasPsicologia));
    }

    // ===================== LISTENERS DE SALONES =====================

    public void addSalonChangeListener(Runnable listener) {
        if (listener != null) {
            salonChangeListeners.add(listener);
        }
    }

    public void removeSalonChangeListener(Runnable listener) {
        salonChangeListeners.remove(listener);
    }

    private void notificarCambioSalones() {
        List<Runnable> copia = new ArrayList<>(salonChangeListeners);
        for (Runnable r : copia) {
            try {
                r.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===================== USUARIOS =====================

    public Usuario autenticarUsuario(String username, String password) {
        for (Usuario usuario : usuarios) {
            if (usuario.getUsername().equals(username) && usuario.getPassword().equals(password)) {
                return usuario;
            }
        }
        return null;
    }

    // ===================== SALONES =====================

    public List<Salon> getSalones() {
        return new ArrayList<>(salones);
    }

    public void agregarSalon(Salon salon) {
        salon.setId(salonIdCounter++);
        salones.add(salon);
        FileManager.guardarSalones(salones);
        System.out.println("Salón agregado y guardado. Total: " + salones.size());
        notificarCambioSalones();
    }

    /**
     * Si el salón está siendo usado en algún horario, NO se puede editar.
     */
    public boolean actualizarSalon(Salon salonActualizado) {
        boolean enUso = horarios.stream()
                .anyMatch(h -> h.getSalon().getId() == salonActualizado.getId());

        if (enUso) {
            return false;
        }

        for (int i = 0; i < salones.size(); i++) {
            if (salones.get(i).getId() == salonActualizado.getId()) {
                salones.set(i, salonActualizado);
                break;
            }
        }

        FileManager.guardarSalones(salones);
        System.out.println("Salón actualizado y guardado.");
        notificarCambioSalones();
        return true;
    }

    /**
     * Si el salón está siendo usado en algún horario, NO se puede eliminar.
     */
    public boolean eliminarSalon(int id) {
        boolean enUso = horarios.stream()
                .anyMatch(h -> h.getSalon().getId() == id);

        if (enUso) {
            return false;
        }

        boolean eliminado = salones.removeIf(s -> s.getId() == id);
        if (eliminado) {
            FileManager.guardarSalones(salones);
            System.out.println("Salón eliminado y guardado. Total: " + salones.size());
            notificarCambioSalones();
        }
        return eliminado;
    }

    // ===================== HORARIOS =====================

    public List<Horario> getHorarios() {
        return new ArrayList<>(horarios);
    }

    public boolean agregarHorario(Horario horario) {
        boolean conflicto = horarios.stream().anyMatch(h ->
                h.getSalon().getId() == horario.getSalon().getId() &&
                        h.getDia().equals(horario.getDia()) &&
                        haySuperposicionHoraria(h.getHoraInicio(), h.getHoraFin(),
                                horario.getHoraInicio(), horario.getHoraFin())
        );

        if (!conflicto) {
            horario.setId(horarioIdCounter++);
            horarios.add(horario);
            FileManager.guardarHorarios(horarios);
            System.out.println("Horario agregado y guardado. Total: " + horarios.size());
            return true;
        }
        return false;
    }

    public boolean haySuperposicionHoraria(String inicio1, String fin1, String inicio2, String fin2) {
        return !(fin1.compareTo(inicio2) <= 0 || inicio1.compareTo(fin2) >= 0);
    }

    public void actualizarHorario(Horario horarioActualizado) {
        for (int i = 0; i < horarios.size(); i++) {
            if (horarios.get(i).getId() == horarioActualizado.getId()) {
                horarios.set(i, horarioActualizado);
                break;
            }
        }
        FileManager.guardarHorarios(horarios);
        System.out.println("Horario actualizado y guardado.");
    }

    public void eliminarHorario(int idHorario) {
        horarios.removeIf(h -> h.getId() == idHorario);
        FileManager.guardarHorarios(horarios);
        System.out.println("Horario eliminado y guardado. Total: " + horarios.size());
    }

    // ===================== GRUPOS / MATERIAS =====================

    public List<Grupo> getGrupos() {
        return new ArrayList<>(grupos);
    }

    public List<Materia> getMateriasPorGrupo(Grupo grupoSeleccionado) {
        if (grupoSeleccionado != null) {
            return new ArrayList<>(grupoSeleccionado.getMaterias());
        }
        return new ArrayList<>();
    }

    public List<String> getDiasSemana() {
        return Arrays.asList("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado");
    }

    public List<String> getHorasDisponibles() {
        List<String> horas = new ArrayList<>();
        for (int i = 7; i <= 19; i++) {
            horas.add(String.format("%02d:00", i));
        }
        return horas;
    }

    public void guardarTodo() {
        FileManager.guardarSalones(salones);
        FileManager.guardarHorarios(horarios);
        System.out.println("Todos los datos guardados manualmente.");
    }
}
