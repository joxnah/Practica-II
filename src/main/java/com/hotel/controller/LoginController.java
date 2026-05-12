package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    @FXML
    public void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("⚠ Completați toate câmpurile!");
            return;
        }
        if (user.equals("admin") && pass.equals("1234")) {
            try {
                Parent root = FXMLLoader.load(
                    getClass().getResource("/com/hotel/view/main_dashboard.fxml"));
                Scene scene = new Scene(root, 1300, 820);
                scene.getStylesheets().add(
                    getClass().getResource("/com/hotel/style/style.css").toExternalForm());
                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("HMS — Dashboard");
                stage.setMinWidth(900);
                stage.setMinHeight(620);
                stage.setMaximized(true);   // ← stretch full screen
                stage.setResizable(true);
            } catch (Exception e) {
                errorLabel.setText("Eroare: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            errorLabel.setText("⚠ Username sau parolă incorectă!");
            passwordField.clear();
        }
    }
}
