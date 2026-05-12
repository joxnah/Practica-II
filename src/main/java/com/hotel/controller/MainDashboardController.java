package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainDashboardController {

    @FXML private StackPane contentArea;
    @FXML private Label     topbarTitle;
    @FXML private TextField searchField;

    @FXML private Button btnDashboard;
    @FXML private Button btnClienti;
    @FXML private Button btnCamere;
    @FXML private Button btnRezervari;
    @FXML private Button btnServicii;
    @FXML private Button btnRapoarte;

    private Button[] navButtons;

    @FXML
    public void initialize() {
        navButtons = new Button[]{
            btnDashboard, btnClienti, btnCamere,
            btnRezervari, btnServicii, btnRapoarte
        };
        showDashboard();
    }

    private void setActive(Button active, String title) {
        for (Button b : navButtons) {
            b.getStyleClass().removeAll("nav-btn-active", "nav-btn");
            b.getStyleClass().add("nav-btn");
        }
        active.getStyleClass().removeAll("nav-btn");
        active.getStyleClass().add("nav-btn-active");
        topbarTitle.setText(title);
    }

    @FXML public void showDashboard() {
        setActive(btnDashboard, "Dashboard");
        loadView("/com/hotel/view/dashboard.fxml");
    }
    @FXML public void showClienti() {
        setActive(btnClienti, "Clienți");
        loadView("/com/hotel/view/clienti.fxml");
    }
    @FXML public void showCamere() {
        setActive(btnCamere, "Camere");
        loadView("/com/hotel/view/camere.fxml");
    }
    @FXML public void showRezervari() {
        setActive(btnRezervari, "Rezervări");
        loadView("/com/hotel/view/rezervari.fxml");
    }
    @FXML public void showServicii() {
        setActive(btnServicii, "Servicii");
        loadView("/com/hotel/view/servicii.fxml");
    }
    @FXML public void showRapoarte() {
        setActive(btnRapoarte, "Rapoarte");
        loadView("/com/hotel/view/rapoarte.fxml");
    }

    public void loadView(String path) {
        // Show skeleton while loading
        VBox skeleton = buildSkeleton();
        contentArea.getChildren().setAll(skeleton);

        // Load on background thread, update UI on FX thread
        new Thread(() -> {
            try {
                Node view = FXMLLoader.load(getClass().getResource(path));
                javafx.application.Platform.runLater(() ->
                    contentArea.getChildren().setAll(view));
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    Label err = new Label("Eroare la încărcare: " + e.getMessage());
                    err.setStyle("-fx-text-fill:#ef4444;-fx-font-size:14px;");
                    contentArea.getChildren().setAll(err);
                    e.printStackTrace();
                });
            }
        }, "view-loader").start();
    }

    private VBox buildSkeleton() {
        VBox box = new VBox(16);
        box.setStyle("-fx-padding:0;");

        // Title skeleton
        javafx.scene.layout.HBox titleRow = new javafx.scene.layout.HBox();
        javafx.scene.layout.Region titleSk = new javafx.scene.layout.Region();
        titleSk.setPrefSize(200, 28);
        titleSk.getStyleClass().add("skeleton-box");
        titleRow.getChildren().add(titleSk);
        box.getChildren().add(titleRow);

        // Cards row skeleton
        javafx.scene.layout.HBox cards = new javafx.scene.layout.HBox(14);
        for (int i = 0; i < 4; i++) {
            javafx.scene.layout.VBox card = new javafx.scene.layout.VBox(8);
            card.setStyle("-fx-background-color:white;-fx-background-radius:14;" +
                "-fx-border-radius:14;-fx-border-color:#e8eef5;-fx-border-width:1;" +
                "-fx-padding:18 22;-fx-min-width:160;");
            card.setMaxWidth(Double.MAX_VALUE);
            javafx.scene.layout.HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);

            javafx.scene.layout.Region r1 = new javafx.scene.layout.Region();
            r1.setPrefSize(80, 12); r1.getStyleClass().add("skeleton-box");
            javafx.scene.layout.Region r2 = new javafx.scene.layout.Region();
            r2.setPrefSize(50, 28); r2.getStyleClass().add("skeleton-box");

            card.getChildren().addAll(r1, r2);
            cards.getChildren().add(card);
        }
        box.getChildren().add(cards);

        // Table skeleton
        javafx.scene.layout.VBox tableCard = new javafx.scene.layout.VBox(10);
        tableCard.setStyle("-fx-background-color:white;-fx-background-radius:14;" +
            "-fx-border-radius:14;-fx-border-color:#e8eef5;-fx-border-width:1;" +
            "-fx-padding:18 20;");
        tableCard.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(tableCard, javafx.scene.layout.Priority.ALWAYS);

        javafx.scene.layout.Region headerSk = new javafx.scene.layout.Region();
        headerSk.setPrefHeight(36); headerSk.setMaxWidth(Double.MAX_VALUE);
        headerSk.getStyleClass().add("skeleton-box");
        tableCard.getChildren().add(headerSk);

        for (int i = 0; i < 6; i++) {
            javafx.scene.layout.Region row = new javafx.scene.layout.Region();
            row.setPrefHeight(42); row.setMaxWidth(Double.MAX_VALUE);
            row.setStyle("-fx-background-color:" + (i%2==0 ? "#f8fafc" : "white") +
                ";-fx-background-radius:6;");
            tableCard.getChildren().add(row);
        }
        box.getChildren().add(tableCard);
        return box;
    }
}
