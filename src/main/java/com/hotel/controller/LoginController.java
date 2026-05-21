package com.hotel.controller;

import com.hotel.service.ThemeService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

  @FXML private TextField usernameField;
  @FXML private PasswordField passwordField;
  @FXML private Label errorLabel;

  @FXML
  public void handleLogin() {
    try {
      Parent root = FXMLLoader.load(getClass().getResource("/com/hotel/view/main_dashboard.fxml"));
      Scene scene = new Scene(root, 1300, 820);
      scene
          .getStylesheets()
          .add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
      ThemeService.applySavedTheme(scene);

      Stage stage = (Stage) usernameField.getScene().getWindow();
      stage.setScene(scene);
      stage.setTitle("HMS - Dashboard");
      stage.setMinWidth(900);
      stage.setMinHeight(620);
      stage.setMaximized(true);
      stage.setResizable(true);
    } catch (Exception e) {
      if (errorLabel != null) {
        errorLabel.setText("Nu s-a putut deschide dashboard-ul: " + e.getMessage());
      }
      e.printStackTrace();
    }
  }
}
