package com.hotel.controller;

import com.hotel.service.ThemeService;
import java.util.HashMap;
import java.util.Map;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainDashboardController {

  @FXML private StackPane contentArea;

  @FXML private Button btnDashboard;
  @FXML private Button btnClienti;
  @FXML private Button btnCamere;
  @FXML private Button btnRezervari;
  @FXML private Button btnServicii;
  @FXML private Button btnRapoarte;
  @FXML private Button btnSettings;

  private Button[] navButtons;
  private final Map<String, Node> viewCache = new HashMap<>();
  private final Map<String, Object> controllerCache = new HashMap<>();

  @FXML
  public void initialize() {
    navButtons =
        new Button[] {
          btnDashboard, btnClienti, btnCamere, btnRezervari, btnServicii, btnRapoarte, btnSettings
        };

    Platform.runLater(() -> ThemeService.applySavedTheme(contentArea.getScene()));
    showDashboard();
  }

  @FXML
  public void showDashboard() {
    setActive(btnDashboard);
    loadView("/com/hotel/view/dashboard.fxml");
  }

  @FXML
  public void showClienti() {
    setActive(btnClienti);
    loadView("/com/hotel/view/clienti.fxml");
  }

  @FXML
  public void showCamere() {
    setActive(btnCamere);
    loadView("/com/hotel/view/camere.fxml");
  }

  @FXML
  public void showRezervari() {
    setActive(btnRezervari);
    loadView("/com/hotel/view/rezervari.fxml");
  }

  @FXML
  public void showServicii() {
    setActive(btnServicii);
    loadView("/com/hotel/view/servicii.fxml");
  }

  @FXML
  public void showRapoarte() {
    setActive(btnRapoarte);
    loadView("/com/hotel/view/rapoarte.fxml");
  }

  @FXML
  public void showSettings() {
    setActive(btnSettings);
    loadView("/com/hotel/view/settings.fxml");
  }

  public void loadView(String path) {
    try {
      Node view = viewCache.get(path);
      boolean cached = view != null;

      if (view == null) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
        view = loader.load();

        Object controller = loader.getController();
        if (controller instanceof DashboardController dashboardController) {
          dashboardController.setMainDashboardController(this);
        }

        viewCache.put(path, view);
        controllerCache.put(path, controller);
      }

      contentArea.getChildren().setAll(view);
      if (cached) {
        refreshView(path);
      }
    } catch (Exception e) {
      Label errorLabel = new Label("Eroare la incarcarea paginii: " + e.getMessage());
      errorLabel.getStyleClass().add("error-message");
      contentArea.getChildren().setAll(errorLabel);
      e.printStackTrace();
    }
  }

  private void setActive(Button activeButton) {
    for (Button button : navButtons) {
      button.getStyleClass().removeAll("nav-btn-active", "nav-btn");
      button.getStyleClass().add("nav-btn");
    }

    activeButton.getStyleClass().removeAll("nav-btn");
    activeButton.getStyleClass().add("nav-btn-active");
  }

  private void refreshView(String path) {
    Object controller = controllerCache.get(path);
    if (controller instanceof DashboardController dashboardController) {
      dashboardController.refresh();
    }
  }
}
