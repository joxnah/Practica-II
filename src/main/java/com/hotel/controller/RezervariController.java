package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.enums.StatusRezervare;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.*;

public class RezervariController {

    @FXML private TableView<String[]> tableRezervari;
    @FXML private TableColumn<String[],String> colClient, colCamera, colPerioad, colStatus, colTotal;
    @FXML private TableColumn<String[],Void> colActiuni;
    @FXML private TextField filterField;
    @FXML private ComboBox<String> filterAct;

    private ObservableList<String[]> rezervari = FXCollections.observableArrayList();
    private ObservableList<String[]> allRezervari = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colClient.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[0]));
        colCamera.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[1]));
        colPerioad.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[2]));
        colStatus.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[3]));
        colTotal.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue()[4]));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setGraphic(null); return; }
                Label badge = new Label(v);
                if ("ACTIVA".equals(v)) badge.getStyleClass().add("badge-active");
                else if ("ANULATA".equals(v)) badge.getStyleClass().add("badge-cancelled");
                else badge.getStyleClass().add("badge-done");
                setGraphic(badge); setText(null);
            }
        });

        addActiuniColumn();
        filterAct.getItems().addAll("Toate", "ACTIVA", "ANULATA", "FINALIZATA");
        tableRezervari.setItems(rezervari);
        loadRezervari();
    }

    private void addActiuniColumn() {
        colActiuni.setCellFactory(col -> new TableCell<>() {
            Button btnDel = new Button("Anulează");
            Button btnDet = new Button("Detalii");
            HBox box = new HBox(6, btnDet, btnDel);
            {
                btnDet.getStyleClass().addAll("btn-secondary", "btn-sm");
                btnDel.getStyleClass().addAll("btn-danger", "btn-sm");
                btnDel.setOnAction(e -> {
                    String[] row = getTableView().getItems().get(getIndex());
                    cancelRezervare(Integer.parseInt(row[5]));
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadRezervari() {
        rezervari.clear();
        allRezervari.clear();
        try (Connection conn = DatabaseManager.connect()) {
            if (conn == null) return;
            ResultSet rs = conn.prepareStatement(
                "SELECT r.id_rezervare, c.nume||' '||c.prenume as client, " +
                "cam.numar, r.data_check_in, r.data_check_out, r.status, r.pret_total " +
                "FROM rezervari r " +
                "JOIN clienti c ON r.id_client=c.id_client " +
                "JOIN camere cam ON r.id_camera=cam.id_camera " +
                "ORDER BY r.id_rezervare DESC").executeQuery();
            while (rs.next()) {
                String[] row = {
                    rs.getString("client"),
                    String.valueOf(rs.getInt("numar")),
                    rs.getDate("data_check_in") + " – " + rs.getDate("data_check_out"),
                    rs.getString("status"),
                    String.format("%.0f MDL", rs.getDouble("pret_total")),
                    String.valueOf(rs.getInt("id_rezervare"))
                };
                allRezervari.add(row);
                rezervari.add(row);
            }
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void filterRezervari() {
        String txt = filterField.getText().toLowerCase();
        String status = filterAct.getValue();
        rezervari.clear();
        for (String[] row : allRezervari) {
            boolean ok = true;
            if (!txt.isEmpty() && !row[0].toLowerCase().contains(txt)) ok = false;
            if (status != null && !status.equals("Toate") && !row[3].equals(status)) ok = false;
            if (ok) rezervari.add(row);
        }
    }

    @FXML
    public void addRezervare() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Rezervare nouă");

        VBox form = new VBox(14);
        form.setPadding(new Insets(24));
        form.setPrefWidth(400);

        Label title = new Label("Adaugă rezervare");
        title.setStyle("-fx-font-size:18px;-fx-font-weight:bold;");

        ComboBox<String> cbClient = new ComboBox<>();
        cbClient.setPromptText("Client *");
        cbClient.setPrefWidth(350);
        ComboBox<String> cbCamera = new ComboBox<>();
        cbCamera.setPromptText("Cameră *");
        cbCamera.setPrefWidth(350);

        // Load clients and rooms
        try (Connection conn = DatabaseManager.connect()) {
            if (conn != null) {
                ResultSet rs = conn.prepareStatement(
                    "SELECT id_client, nume||' '||prenume FROM clienti ORDER BY nume").executeQuery();
                while (rs.next())
                    cbClient.getItems().add(rs.getInt(1) + " - " + rs.getString(2));

                rs = conn.prepareStatement(
                    "SELECT id_camera, numar, tip, pret_noapte FROM camere WHERE disponibila=true ORDER BY numar").executeQuery();
                while (rs.next())
                    cbCamera.getItems().add(rs.getInt(1) + " - Camera " + rs.getInt(2) +
                        " (" + rs.getString(3) + ") " + rs.getDouble(4) + " MDL/noapte");
            }
        } catch (Exception e) { }

        DatePicker dpIn  = new DatePicker();
        dpIn.setPromptText("Data check-in");
        DatePicker dpOut = new DatePicker();
        dpOut.setPromptText("Data check-out");

        Label errLbl = new Label("");
        errLbl.setStyle("-fx-text-fill:#dc2626;");

        Button btnSave = new Button("Adaugă rezervare");
        btnSave.getStyleClass().add("btn-primary");
        Button btnCancel = new Button("Anulează");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> dialog.close());

        btnSave.setOnAction(e -> {
            if (cbClient.getValue() == null || cbCamera.getValue() == null ||
                dpIn.getValue() == null || dpOut.getValue() == null) {
                errLbl.setText("Completați toate câmpurile!"); return;
            }
            if (!dpOut.getValue().isAfter(dpIn.getValue())) {
                errLbl.setText("Data check-out trebuie să fie după check-in!"); return;
            }
            try (Connection conn = DatabaseManager.connect()) {
                int idClient = Integer.parseInt(cbClient.getValue().split(" - ")[0]);
                int idCamera = Integer.parseInt(cbCamera.getValue().split(" - ")[0]);
                double pretNoapte = Double.parseDouble(
                    cbCamera.getValue().replaceAll(".*\\) ([0-9.]+) MDL.*","$1"));
                long nopti = dpIn.getValue().until(dpOut.getValue(),
                    java.time.temporal.ChronoUnit.DAYS);
                double total = pretNoapte * nopti;

                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO rezervari(id_client,id_camera,data_check_in,data_check_out,status,pret_total) " +
                    "VALUES(?,?,?,?,'ACTIVA',?)");
                ps.setInt(1, idClient);
                ps.setInt(2, idCamera);
                ps.setDate(3, Date.valueOf(dpIn.getValue()));
                ps.setDate(4, Date.valueOf(dpOut.getValue()));
                ps.setDouble(5, total);
                ps.executeUpdate();

                // Mark room as unavailable
                PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE camere SET disponibila=false WHERE id_camera=?");
                ps2.setInt(1, idCamera);
                ps2.executeUpdate();

                dialog.close();
                loadRezervari();
            } catch (Exception ex) {
                errLbl.setText("Eroare: " + ex.getMessage());
            }
        });

        HBox buttons = new HBox(10, btnSave, btnCancel);
        form.getChildren().addAll(title, cbClient, cbCamera, dpIn, dpOut, errLbl, buttons);
        Scene sc = new Scene(form);
        sc.getStylesheets().add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
        dialog.setScene(sc);
        dialog.showAndWait();
    }

    private void cancelRezervare(int id) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Anulezi rezervarea #" + id + "?");
        a.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try (Connection conn = DatabaseManager.connect()) {
                    PreparedStatement ps = conn.prepareStatement(
                        "UPDATE rezervari SET status='ANULATA' WHERE id_rezervare=?");
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    loadRezervari();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
                }
            }
        });
    }
}
