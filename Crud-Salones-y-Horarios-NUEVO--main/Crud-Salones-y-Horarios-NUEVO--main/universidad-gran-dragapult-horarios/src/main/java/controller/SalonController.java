package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Salon;
import model.Utileria;
import service.DatabaseService;

public class SalonController {

    @FXML private TableView<Salon> salonTable;
    @FXML private TableColumn<Salon, Integer> colId;
    @FXML private TableColumn<Salon, String> colNombre;
    @FXML private TableColumn<Salon, Integer> colCapacidad;
    @FXML private TableColumn<Salon, String> colTipo;
    @FXML private TableColumn<Salon, String> colUtileria;
    @FXML private TableColumn<Salon, String> colFlujoAire; // columna con iconos

    @FXML private TextField nombreField;
    @FXML private TextField capacidadField;
    @FXML private ComboBox<String> tipoComboBox;
    @FXML private TextField utileriaField;
    @FXML private TextField cantidadUtileriaField;
    @FXML private ComboBox<String> flujoAireComboBox;

    private final DatabaseService databaseService;
    private ObservableList<Salon> salonList;

    public SalonController() {
        this.databaseService = DatabaseService.getInstance();
    }

    @FXML
    public void initialize() {

        // =================== CONFIG TABLA ===================

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidad"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));

        // Utilería: nombre + cantidad
        colUtileria.setCellValueFactory(cellData -> {
            Utileria u = cellData.getValue().getUtileria();
            String texto = (u != null)
                    ? u.getNombre() + " (" + u.getCantidad() + ")"
                    : "";
            return new SimpleStringProperty(texto);
        });

        // Flujo de aire con iconos ❄️ / 🌀
        colFlujoAire.setCellValueFactory(cellData -> {
            String flujo = cellData.getValue().getFlujoAire();
            if (flujo == null || flujo.isBlank()) {
                return new SimpleStringProperty("ℹ️ Sin especificar");
            }

            String icono;
            if ("Aire acondicionado".equalsIgnoreCase(flujo)) {
                icono = "❄️ ";
            } else if ("Ventilador".equalsIgnoreCase(flujo)) {
                icono = "🌀 ";
            } else {
                icono = "ℹ️ ";
            }

            return new SimpleStringProperty(icono + flujo);
        });

        // =================== COMBOS ===================

        tipoComboBox.setItems(FXCollections.observableArrayList(
                "Teoría", "Laboratorio", "Computación", "Práctica"
        ));

        flujoAireComboBox.setItems(FXCollections.observableArrayList(
                "Ventilador",
                "Aire acondicionado"
        ));

        // Autocompletar utilería según el tipo
        tipoComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                switch (newVal) {
                    case "Teoría" -> {
                        utileriaField.setText("Sillas acolchadas + Proyector");
                        if (!capacidadField.getText().isBlank()) {
                            cantidadUtileriaField.setText(capacidadField.getText());
                        }
                    }
                    case "Laboratorio" -> {
                        utileriaField.setText("Mesas altas + Puestos de laboratorio");
                        if (!capacidadField.getText().isBlank()) {
                            cantidadUtileriaField.setText(capacidadField.getText());
                        }
                    }
                    case "Computación" -> {
                        utileriaField.setText("Puestos de computador");
                        if (!capacidadField.getText().isBlank()) {
                            cantidadUtileriaField.setText(capacidadField.getText());
                        }
                    }
                    case "Práctica" -> {
                        utileriaField.setText("Puestos de trabajo prácticos");
                        if (!capacidadField.getText().isBlank()) {
                            cantidadUtileriaField.setText(capacidadField.getText());
                        }
                    }
                }
            }
        });

        // =================== DATOS INICIALES ===================

        cargarSalones();

        // Escuchar cambios globales en salones (por si otra ventana cambia algo)
        databaseService.addSalonChangeListener(this::cargarSalones);

        // Cuando seleccionas un salón en la tabla, lo cargamos en el formulario
        salonTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> mostrarSalonSeleccionado(newValue)
        );
    }

    // =================== AUXILIARES ===================

    private void cargarSalones() {
        salonList = FXCollections.observableArrayList(databaseService.getSalones());
        salonTable.setItems(salonList);
        salonTable.refresh();
    }

    private void mostrarSalonSeleccionado(Salon salon) {
        if (salon == null) {
            limpiarCampos();
            return;
        }

        nombreField.setText(salon.getNombre());
        capacidadField.setText(String.valueOf(salon.getCapacidad()));
        tipoComboBox.setValue(salon.getTipo());

        if (salon.getUtileria() != null) {
            utileriaField.setText(salon.getUtileria().getNombre());
            cantidadUtileriaField.setText(String.valueOf(salon.getUtileria().getCantidad()));
        } else {
            utileriaField.clear();
            cantidadUtileriaField.clear();
        }

        flujoAireComboBox.setValue(salon.getFlujoAire());
    }

    private void limpiarCampos() {
        nombreField.clear();
        capacidadField.clear();
        tipoComboBox.setValue(null);
        utileriaField.clear();
        cantidadUtileriaField.clear();
        flujoAireComboBox.setValue(null);
        salonTable.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private boolean validarCampos() {
        String nombre = nombreField.getText();
        String capacidadStr = capacidadField.getText();
        String tipo = tipoComboBox.getValue();
        String flujo = flujoAireComboBox.getValue();

        if (nombre == null || nombre.isBlank()) {
            mostrarAlerta("Error", "El nombre del salón es obligatorio.", Alert.AlertType.ERROR);
            return false;
        }

        if (capacidadStr == null || capacidadStr.isBlank()) {
            mostrarAlerta("Error", "La capacidad del salón es obligatoria.", Alert.AlertType.ERROR);
            return false;
        }

        try {
            int capacidad = Integer.parseInt(capacidadStr);
            if (capacidad <= 0) {
                mostrarAlerta("Error", "La capacidad debe ser mayor que cero.", Alert.AlertType.ERROR);
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "La capacidad debe ser un número válido.", Alert.AlertType.ERROR);
            return false;
        }

        if (tipo == null || tipo.isBlank()) {
            mostrarAlerta("Error", "Debe seleccionar un tipo de salón.", Alert.AlertType.ERROR);
            return false;
        }

        if (flujo == null || flujo.isBlank()) {
            mostrarAlerta("Error", "Debe seleccionar un tipo de flujo de aire.", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    // =================== CRUD ===================

    @FXML
    private void handleAgregarSalon() {
        if (!validarCampos()) return;

        String nombre = nombreField.getText();
        int capacidad = Integer.parseInt(capacidadField.getText());
        String tipo = tipoComboBox.getValue();
        String flujoAire = flujoAireComboBox.getValue();

        String tipoUtileria = utileriaField.getText();
        String cantidadUtileriaStr = cantidadUtileriaField.getText();

        int cantidadUtileria = 0;
        if (tipoUtileria != null && !tipoUtileria.isBlank()
                && cantidadUtileriaStr != null && !cantidadUtileriaStr.isBlank()) {
            try {
                cantidadUtileria = Integer.parseInt(cantidadUtileriaStr);
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "La cantidad de utilería debe ser un número válido.", Alert.AlertType.ERROR);
                return;
            }
        }

        Utileria utileria = null;
        if (tipoUtileria != null && !tipoUtileria.isBlank()) {
            utileria = new Utileria(tipoUtileria, cantidadUtileria);
        }

        Salon nuevoSalon = new Salon(0, nombre, capacidad, tipo, utileria, flujoAire);

        databaseService.agregarSalon(nuevoSalon);
        limpiarCampos();
        mostrarAlerta("Éxito", "Salón agregado correctamente.", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleActualizarSalon() {
        Salon salonSeleccionado = salonTable.getSelectionModel().getSelectedItem();
        if (salonSeleccionado == null) {
            mostrarAlerta("Error", "Por favor seleccione un salón para actualizar.", Alert.AlertType.ERROR);
            return;
        }

        if (!validarCampos()) return;

        String nombre = nombreField.getText();
        int capacidad = Integer.parseInt(capacidadField.getText());
        String tipo = tipoComboBox.getValue();
        String flujoAire = flujoAireComboBox.getValue();

        String tipoUtileria = utileriaField.getText();
        String cantidadUtileriaStr = cantidadUtileriaField.getText();

        int cantidadUtileria = 0;
        if (tipoUtileria != null && !tipoUtileria.isBlank()
                && cantidadUtileriaStr != null && !cantidadUtileriaStr.isBlank()) {
            try {
                cantidadUtileria = Integer.parseInt(cantidadUtileriaStr);
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "La cantidad de utilería debe ser un número válido.", Alert.AlertType.ERROR);
                return;
            }
        }

        Utileria utileria = null;
        if (tipoUtileria != null && !tipoUtileria.isBlank()) {
            utileria = new Utileria(tipoUtileria, cantidadUtileria);
        }

        salonSeleccionado.setNombre(nombre);
        salonSeleccionado.setCapacidad(capacidad);
        salonSeleccionado.setTipo(tipo);
        salonSeleccionado.setUtileria(utileria);
        salonSeleccionado.setFlujoAire(flujoAire);

        boolean actualizado = databaseService.actualizarSalon(salonSeleccionado);
        if (actualizado) {
            mostrarAlerta("Éxito", "Salón actualizado correctamente.", Alert.AlertType.INFORMATION);
        } else {
            mostrarAlerta(
                    "Edición bloqueada",
                    "Este salón está siendo utilizado en al menos un horario.\n" +
                            "Primero elimine o modifique esos horarios y luego intente editar el salón.",
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void handleEliminarSalon() {
        Salon salonSeleccionado = salonTable.getSelectionModel().getSelectedItem();
        if (salonSeleccionado == null) {
            mostrarAlerta("Error", "Por favor seleccione un salón para eliminar.", Alert.AlertType.ERROR);
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("Eliminar Salón");
        confirmacion.setContentText("¿Está seguro de que desea eliminar el salón: " + salonSeleccionado.getNombre() + "?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        boolean eliminado = databaseService.eliminarSalon(salonSeleccionado.getId());
        if (eliminado) {
            limpiarCampos();
            mostrarAlerta("Éxito", "Salón eliminado correctamente.", Alert.AlertType.INFORMATION);
        } else {
            mostrarAlerta(
                    "Eliminación bloqueada",
                    "Este salón está siendo utilizado en al menos un horario.\n" +
                            "No puede eliminarse hasta que esos horarios sean eliminados.",
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void handleLimpiar() {
        limpiarCampos();
    }
}
