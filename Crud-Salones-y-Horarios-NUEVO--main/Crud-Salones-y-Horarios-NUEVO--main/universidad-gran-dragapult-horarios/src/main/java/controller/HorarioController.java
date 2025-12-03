package controller;

import model.*;
import service.DatabaseService;
import service.HorarioService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class HorarioController {

    @FXML private TableView<Horario> horarioTable;
    @FXML private TableColumn<Horario, String> colDia;
    @FXML private TableColumn<Horario, String> colHoraInicio;
    @FXML private TableColumn<Horario, String> colHoraFin;
    @FXML private TableColumn<Horario, String> colSalon;
    @FXML private TableColumn<Horario, String> colGrupo;
    @FXML private TableColumn<Horario, String> colMateria;
    @FXML private TableColumn<Horario, Integer> colEstudiantes;

    @FXML private ComboBox<String> diaComboBox;
    @FXML private ComboBox<String> horaInicioComboBox;
    @FXML private ComboBox<String> horaFinComboBox;
    @FXML private ComboBox<Salon> salonComboBox;
    @FXML private ComboBox<Grupo> grupoComboBox;
    @FXML private ComboBox<Materia> materiaComboBox;

    @FXML private TextField cantidadEstudiantesField;

    private final DatabaseService databaseService;
    private final HorarioService horarioService;
    private ObservableList<Horario> horarioList;

    public HorarioController() {
        this.databaseService = DatabaseService.getInstance();
        this.horarioService = new HorarioService();
    }

    @FXML
    private void initialize() {
        colDia.setCellValueFactory(new PropertyValueFactory<>("dia"));
        colHoraInicio.setCellValueFactory(new PropertyValueFactory<>("horaInicio"));
        colHoraFin.setCellValueFactory(new PropertyValueFactory<>("horaFin"));

        // 🔹 Aquí mostramos nombre + flujo de aire
        colSalon.setCellValueFactory(cellData -> {
            Salon s = cellData.getValue().getSalon();
            String flujo = (s.getFlujoAire() != null && !s.getFlujoAire().isBlank())
                    ? s.getFlujoAire()
                    : "Sin flujo";
            String texto = s.getNombre() + " (" + flujo + ")";
            return new javafx.beans.property.SimpleStringProperty(texto);
        });

        colGrupo.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getGrupo().getNombre()
                )
        );

        colMateria.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getMateria().getNombre()
                )
        );

        colEstudiantes.setCellValueFactory(new PropertyValueFactory<>("cantidadEstudiantes"));

        diaComboBox.setItems(FXCollections.observableArrayList(databaseService.getDiasSemana()));
        horaInicioComboBox.setItems(FXCollections.observableArrayList(databaseService.getHorasDisponibles()));
        horaFinComboBox.setItems(FXCollections.observableArrayList(databaseService.getHorasDisponibles()));

        actualizarSalonesDisponibles();
        grupoComboBox.setItems(FXCollections.observableArrayList(databaseService.getGrupos()));

        databaseService.addSalonChangeListener(this::actualizarSalonesDisponibles);

        grupoComboBox.setOnAction(event -> actualizarMaterias());

        cargarHorarios();

        horarioTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> mostrarDetallesHorario(newValue)
        );
    }

    private void actualizarMaterias() {
        Grupo grupoSeleccionado = grupoComboBox.getValue();
        if (grupoSeleccionado != null) {
            materiaComboBox.setItems(FXCollections.observableArrayList(
                    databaseService.getMateriasPorGrupo(grupoSeleccionado)
            ));
        } else {
            materiaComboBox.getItems().clear();
        }
    }

    private void cargarHorarios() {
        horarioList = FXCollections.observableArrayList(databaseService.getHorarios());
        horarioTable.setItems(horarioList);
    }

    private void actualizarSalonesDisponibles() {
        Salon seleccionado = salonComboBox.getValue();
        ObservableList<Salon> nuevosSalones =
                FXCollections.observableArrayList(databaseService.getSalones());
        salonComboBox.setItems(nuevosSalones);

        if (seleccionado != null) {
            for (Salon s : nuevosSalones) {
                if (s.getId() == seleccionado.getId()) {
                    salonComboBox.setValue(s);
                    return;
                }
            }
            salonComboBox.setValue(null);
        }
    }

    private void mostrarDetallesHorario(Horario horario) {
        if (horario != null) {
            diaComboBox.setValue(horario.getDia());
            horaInicioComboBox.setValue(horario.getHoraInicio());
            horaFinComboBox.setValue(horario.getHoraFin());
            salonComboBox.setValue(horario.getSalon());
            grupoComboBox.setValue(horario.getGrupo());
            materiaComboBox.setValue(horario.getMateria());
            cantidadEstudiantesField.setText(String.valueOf(horario.getCantidadEstudiantes()));
        }
    }

    @FXML
    private void handleAgregarHorario() {

        if (!validarCampos()) {
            return;
        }

        String cantidadStr = cantidadEstudiantesField.getText();
        if (cantidadStr == null || cantidadStr.isBlank()) {
            mostrarAlerta("Error", "Ingrese la cantidad de estudiantes.", Alert.AlertType.ERROR);
            return;
        }

        int cantidadEstudiantes;
        try {
            cantidadEstudiantes = Integer.parseInt(cantidadStr);
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "La cantidad de estudiantes debe ser un número entero.", Alert.AlertType.ERROR);
            return;
        }

        if (cantidadEstudiantes <= 0) {
            mostrarAlerta("Error", "La cantidad de estudiantes debe ser mayor que cero.", Alert.AlertType.ERROR);
            return;
        }

        String dia = diaComboBox.getValue();
        String horaInicio = horaInicioComboBox.getValue();
        String horaFin = horaFinComboBox.getValue();
        Salon salon = salonComboBox.getValue();
        Grupo grupo = grupoComboBox.getValue();
        Materia materia = materiaComboBox.getValue();

        Horario nuevoHorario = new Horario(
                0,
                dia,
                horaInicio,
                horaFin,
                salon,
                grupo,
                materia,
                cantidadEstudiantes
        );

        boolean agregado = databaseService.agregarHorario(nuevoHorario);

        if (agregado) {
            cargarHorarios();
            limpiarCampos();
            mostrarAlerta("Éxito", "Horario agregado correctamente.", Alert.AlertType.INFORMATION);
        } else {
            mostrarAlerta("Conflicto de Horario",
                    "El salón ya está ocupado en ese horario. Por favor seleccione otro horario o salón.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleActualizarHorario() {
        Horario horarioSeleccionado = horarioTable.getSelectionModel().getSelectedItem();

        if (horarioSeleccionado == null) {
            mostrarAlerta("Error", "Por favor seleccione un horario para actualizar.", Alert.AlertType.ERROR);
            return;
        }

        if (!validarCampos()) {
            return;
        }

        String cantidadStr = cantidadEstudiantesField.getText();
        if (cantidadStr == null || cantidadStr.isBlank()) {
            mostrarAlerta("Error", "Ingrese la cantidad de estudiantes.", Alert.AlertType.ERROR);
            return;
        }

        int cantidadEstudiantes;
        try {
            cantidadEstudiantes = Integer.parseInt(cantidadStr);
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "La cantidad de estudiantes debe ser un número entero.", Alert.AlertType.ERROR);
            return;
        }

        if (cantidadEstudiantes <= 0) {
            mostrarAlerta("Error", "La cantidad de estudiantes debe ser mayor que cero.", Alert.AlertType.ERROR);
            return;
        }

        String dia = diaComboBox.getValue();
        String horaInicio = horaInicioComboBox.getValue();
        String horaFin = horaFinComboBox.getValue();
        Salon salon = salonComboBox.getValue();
        Grupo grupo = grupoComboBox.getValue();
        Materia materia = materiaComboBox.getValue();

        String diaOriginal = horarioSeleccionado.getDia();
        String horaInicioOriginal = horarioSeleccionado.getHoraInicio();
        String horaFinOriginal = horarioSeleccionado.getHoraFin();
        Salon salonOriginal = horarioSeleccionado.getSalon();

        horarioSeleccionado.setDia(dia);
        horarioSeleccionado.setHoraInicio(horaInicio);
        horarioSeleccionado.setHoraFin(horaFin);
        horarioSeleccionado.setSalon(salon);
        horarioSeleccionado.setGrupo(grupo);
        horarioSeleccionado.setMateria(materia);
        horarioSeleccionado.setCantidadEstudiantes(cantidadEstudiantes);

        boolean conflicto = databaseService.getHorarios().stream().anyMatch(h ->
                h.getId() != horarioSeleccionado.getId() &&
                        h.getSalon().getId() == salon.getId() &&
                        h.getDia().equals(dia) &&
                        databaseService.haySuperposicionHoraria(h.getHoraInicio(), h.getHoraFin(),
                                horaInicio, horaFin)
        );

        if (!conflicto) {
            databaseService.actualizarHorario(horarioSeleccionado);
            cargarHorarios();
            limpiarCampos();
            mostrarAlerta("Éxito", "Horario actualizado correctamente.", Alert.AlertType.INFORMATION);
        } else {
            horarioSeleccionado.setDia(diaOriginal);
            horarioSeleccionado.setHoraInicio(horaInicioOriginal);
            horarioSeleccionado.setHoraFin(horaFinOriginal);
            horarioSeleccionado.setSalon(salonOriginal);

            mostrarAlerta("Conflicto de Horario",
                    "El salón ya está ocupado en ese horario. Por favor seleccione otro horario o salón.",
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleEliminarHorario() {
        Horario horarioSeleccionado = horarioTable.getSelectionModel().getSelectedItem();
        if (horarioSeleccionado != null) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar Eliminación");
            confirmacion.setHeaderText("Eliminar Horario");
            confirmacion.setContentText("¿Está seguro de que desea eliminar este horario?");

            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                databaseService.eliminarHorario(horarioSeleccionado.getId());
                cargarHorarios();
                limpiarCampos();
                mostrarAlerta("Éxito", "Horario eliminado correctamente.", Alert.AlertType.INFORMATION);
            }
        } else {
            mostrarAlerta("Error", "Por favor seleccione un horario para eliminar.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleLimpiar() {
        limpiarCampos();
    }

    private boolean validarCampos() {
        String dia = diaComboBox.getValue();
        String horaInicio = horaInicioComboBox.getValue();
        String horaFin = horaFinComboBox.getValue();
        Salon salon = salonComboBox.getValue();
        Grupo grupo = grupoComboBox.getValue();
        Materia materia = materiaComboBox.getValue();

        if (dia == null || horaInicio == null || horaFin == null ||
                salon == null || grupo == null || materia == null) {
            mostrarAlerta("Error", "Todos los campos son obligatorios.", Alert.AlertType.ERROR);
            return false;
        }

        if (horaInicio.compareTo(horaFin) >= 0) {
            mostrarAlerta("Error", "La hora de inicio debe ser anterior a la hora de fin.", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        diaComboBox.setValue(null);
        horaInicioComboBox.setValue(null);
        horaFinComboBox.setValue(null);
        salonComboBox.setValue(null);
        grupoComboBox.setValue(null);
        materiaComboBox.setValue(null);
        cantidadEstudiantesField.clear();
        horarioTable.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
