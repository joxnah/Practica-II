package com.hotel.controller;

import com.hotel.db.ConnectionPool;
import com.hotel.db.DatabaseManager.ConnectionTestResult;
import com.hotel.service.ThemeService;
import com.hotel.service.ThemeService.ThemeColor;
import com.hotel.service.ThemeService.ThemeMode;
import com.hotel.service.ThemeService.ThemeSettings;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;

public class SettingsController {

  @FXML private ComboBox<ThemeColor> themeComboBox;
  @FXML private ToggleGroup modeToggleGroup;
  @FXML private RadioButton lightModeRadio;
  @FXML private RadioButton darkModeRadio;
  @FXML private Label confirmationLabel;
  @FXML private Button testConnectionButton;
  @FXML private Label databaseStatusLabel;

  @FXML
  public void initialize() {
    themeComboBox.setItems(FXCollections.observableArrayList(ThemeColor.values()));
    loadSavedSettings();
    setDatabaseStatus("Conexiunea la baza de date nu a fost testata inca.", "muted-text");

    themeComboBox.valueProperty().addListener((obs, oldValue, newValue) -> applyPreview());
    modeToggleGroup
        .selectedToggleProperty()
        .addListener((obs, oldValue, newValue) -> applyPreview());
  }

  @FXML
  public void saveSettings() {
    ThemeSettings settings = collectSettings();
    ThemeService.saveSettings(settings);
    ThemeService.applyTheme(themeComboBox.getScene(), settings);
    confirmationLabel.setText("Setarile au fost salvate cu succes.");
  }

  @FXML
  public void resetSettings() {
    ThemeService.resetSettings();
    loadSavedSettings();
    ThemeService.applySavedTheme(themeComboBox.getScene());
    confirmationLabel.setText("Setarile au fost resetate la valorile implicite.");
  }

  @FXML
  public void testDatabaseConnection() {
    testConnectionButton.setDisable(true);
    setDatabaseStatus("Se testeaza conexiunea la baza de date...", "muted-text");

    Task<ConnectionTestResult> task =
        new Task<>() {
          @Override
          protected ConnectionTestResult call() {
            return ConnectionPool.testConnection();
          }
        };

    task.setOnSucceeded(
        event -> {
          testConnectionButton.setDisable(false);
          ConnectionTestResult result = task.getValue();

          if (result.isSuccess()) {
            setDatabaseStatus(
                "Conectat la BD in "
                    + result.getDurationMs()
                    + " ms. "
                    + compactMessage(result.getMessage()),
                "success-message");
          } else {
            setDatabaseStatus(
                "Eroare conectare BD dupa "
                    + result.getDurationMs()
                    + " ms: "
                    + result.getMessage(),
                "error-message");
          }
        });

    task.setOnFailed(
        event -> {
          testConnectionButton.setDisable(false);
          Throwable error = task.getException();
          setDatabaseStatus(
              "Eroare conectare BD: " + (error == null ? "necunoscuta" : error.getMessage()),
              "error-message");
        });

    Thread thread = new Thread(task, "db-connection-test");
    thread.setDaemon(true);
    thread.start();
  }

  private void loadSavedSettings() {
    ThemeSettings settings = ThemeService.loadSettings();
    themeComboBox.setValue(settings.getColor());
    if (settings.getMode() == ThemeMode.DARK) {
      darkModeRadio.setSelected(true);
    } else {
      lightModeRadio.setSelected(true);
    }
  }

  private ThemeSettings collectSettings() {
    ThemeColor color =
        themeComboBox.getValue() == null ? ThemeColor.BLUE : themeComboBox.getValue();
    ThemeMode mode = darkModeRadio.isSelected() ? ThemeMode.DARK : ThemeMode.LIGHT;
    return new ThemeSettings(color, mode);
  }

  private void applyPreview() {
    if (themeComboBox.getScene() != null) {
      ThemeService.applyTheme(themeComboBox.getScene(), collectSettings());
      confirmationLabel.setText("");
    }
  }

  private void setDatabaseStatus(String message, String styleClass) {
    databaseStatusLabel.setText(message);
    databaseStatusLabel.getStyleClass().removeAll("muted-text", "success-message", "error-message");
    databaseStatusLabel.getStyleClass().add(styleClass);
  }

  private String compactMessage(String message) {
    if (message == null || message.isBlank()) {
      return "";
    }

    int commaIndex = message.indexOf(',');
    String compact = commaIndex > 0 ? message.substring(0, commaIndex) : message;
    return compact.length() > 90 ? compact.substring(0, 90) + "..." : compact;
  }
}
