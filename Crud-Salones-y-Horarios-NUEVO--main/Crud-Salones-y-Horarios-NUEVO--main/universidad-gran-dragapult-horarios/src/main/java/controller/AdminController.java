package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminController {

    // Agrega una referencia al botón en el FXML
    @FXML
    private Button btnCerrarSesion;

    @FXML
    private void handleGestionSalones() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/salon-management.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestión de Salones - Universidad Gran Dragapult");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cargar la gestión de salones: " + e.getMessage());
        }
    }

    @FXML
    private void handleGestionHorarios() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/horario-management.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestión de Horarios - Universidad Gran Dragapult");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cargar la gestión de horarios: " + e.getMessage());
        }
    }

    @FXML
    private void handleCerrarSesion() {
        try {
            // Obtener la ventana actual a través del escenario
            Stage currentStage = (Stage) btnCerrarSesion.getScene().getWindow();

            // Cerrar la ventana actual
            currentStage.close();

            // Abrir nueva ventana de login
            abrirLogin();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cerrar la sesión: " + e.getMessage());
        }
    }

    private void abrirLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(root, 400, 400));
            loginStage.setTitle("Login - Universidad Gran Dragapult");
            loginStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de login: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}