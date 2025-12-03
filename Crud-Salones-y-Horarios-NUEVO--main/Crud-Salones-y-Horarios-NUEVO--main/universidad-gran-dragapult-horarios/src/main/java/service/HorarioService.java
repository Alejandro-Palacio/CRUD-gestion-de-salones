package service;

import model.*;
import java.util.*;

public class HorarioService {
    private DatabaseService databaseService;

    public HorarioService() {
        this.databaseService = DatabaseService.getInstance();
    }

    public List<Horario> obtenerHorariosPorSalon(int salonId) {
        return databaseService.getHorarios().stream()
                .filter(h -> h.getSalon().getId() == salonId)
                .toList();
    }

    public List<Horario> obtenerHorariosPorGrupo(String grupoNombre) {
        return databaseService.getHorarios().stream()
                .filter(h -> h.getGrupo().getNombre().equals(grupoNombre))
                .toList();
    }

    public boolean verificarDisponibilidad(String dia, String horaInicio, String horaFin, Salon salon) {
        return databaseService.getHorarios().stream()
                .noneMatch(h -> h.getSalon().getId() == salon.getId() &&
                        h.getDia().equals(dia) &&
                        databaseService.haySuperposicionHoraria(
                                h.getHoraInicio(), h.getHoraFin(), horaInicio, horaFin));
    }
}