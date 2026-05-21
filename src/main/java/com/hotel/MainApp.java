package com.hotel;

import com.hotel.db.ConnectionPool;
import com.hotel.service.ThemeService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

  @Override
  public void init() {
    // warm up pool before UI starts (runs on non-FX thread)
    new Thread(ConnectionPool::init, "pool-init").start();
  }

  @Override
  public void start(Stage stage) throws Exception {
    Parent root = FXMLLoader.load(getClass().getResource("/com/hotel/view/login.fxml"));
    Scene scene = new Scene(root, 920, 620);
    scene
        .getStylesheets()
        .add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
    ThemeService.applySavedTheme(scene);
    stage.setTitle("Hotel Management System");
    stage.setScene(scene);
    stage.setMinWidth(800);
    stage.setMinHeight(560);
    stage.setResizable(true);
    stage.show();
  }

  public static void main(String[] args) {
    launch();
  }
}
