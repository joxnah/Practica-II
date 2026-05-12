package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.enums.TipCamera;
import com.hotel.model.Camera;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.*;

public class CamereController {

    @FXML private TableView<Camera> tableCamere;
    @FXML private TableColumn<Camera,Integer> colId, colNumar, colEtaj;
    @FXML private TableColumn<Camera,String> colTip;
    @FXML private TableColumn<Camera,Double> colPret;
    @FXML private TableColumn<Camera,Boolean> colDisponibila;
    @FXML private TableColumn<Camera,Void> colActiuni;
    @FXML private ComboBox<String> comboTip, comboDisp;

    private ObservableList<Camera> camere = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idCamera"));
        colNumar.setCellValueFactory(new PropertyValueFactory<>("numar"));
        colTip.setCellValueFactory(new PropertyValueFactory<>("tip"));
        colEtaj.setCellValueFactory(new PropertyValueFactory<>("etaj"));
        colPret.setCellValueFactory(new PropertyValueFactory<>("pretNoapte"));
        colDisponibila.setCellValueFactory(new PropertyValueFactory<>("disponibila"));

        colDisponibila.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setGraphic(null); return; }
                Label badge = new Label(v ? "✓ Da" : "✗ Nu");
                badge.getStyleClass().add(v ? "badge-active" : "badge-cancelled");
                setGraphic(badge); setText(null);
            }
        });

        addActiuniColumn();
        comboTip.getItems().addAll("Toate", "SIMPLA", "DUBLA", "APARTAMENT", "SUITE");
        comboDisp.getItems().addAll("Toate", "Disponibilă", "Ocupată");
        tableCamere.setItems(camere);
        loadCamere();
    }

    private void addActiuniColumn() {
        colActiuni.setCellFactory(col -> new TableCell<>() {
            Button btnEdit = new Button("Edit");
            Button btnDel  = new Button("Șterge");
            HBox box = new HBox(6, btnEdit, btnDel);
            {
                btnEdit.getStyleClass().addAll("btn-warning", "btn-sm");
                btnDel.getStyleClass().addAll("btn-danger", "btn-sm");
                btnEdit.setOnAction(e -> showCameraDialog(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e -> deleteCamera(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadCamere() {
        camere.clear();
        try (Connection conn = DatabaseManager.connect()) {
            if (conn == null) return;
            ResultSet rs = conn.prepareStatement(
                "SELECT * FROM camere ORDER BY numar").executeQuery();
            while (rs.next()) {
                camere.add(new Camera(
                    rs.getInt("id_camera"),
                    rs.getInt("numar"),
                    TipCamera.valueOf(rs.getString("tip")),
                    rs.getDouble("pret_noapte"),
                    rs.getBoolean("disponibila"),
                    rs.getInt("etaj")
                ));
            }
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void filterCamere() {
        String tip  = comboTip.getValue();
        String disp = comboDisp.getValue();
        ObservableList<Camera> filtered = FXCollections.observableArrayList();
        for (Camera c : camere) {
            boolean ok = true;
            if (tip  != null && !tip.equals("Toate")       && !c.getTip().name().equals(tip)) ok = false;
            if (disp != null && disp.equals("Disponibilă") && !c.isDisponibila())             ok = false;
            if (disp != null && disp.equals("Ocupată")     &&  c.isDisponibila())             ok = false;
            if (ok) filtered.add(c);
        }
        tableCamere.setItems(filtered);
    }

    @FXML
    public void addCamera() {
        showCameraDialog(null);
    }

    private void showCameraDialog(Camera existing) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(existing == null ? "Adaugă cameră" : "Editează cameră");

        VBox form = new VBox(14);
        form.setPadding(new Insets(24));
        form.setPrefWidth(380);

        Label title = new Label(existing == null ? "Cameră nouă" : "Editează camera " + (existing != null ? existing.getNumar() : ""));
        title.setStyle("-fx-font-size:18px;-fx-font-weight:bold;");

        TextField fNumar = new TextField(existing != null ? String.valueOf(existing.getNumar()) : "");
        fNumar.setPromptText("Număr cameră *");
        TextField fEtaj = new TextField(existing != null ? String.valueOf(existing.getEtaj()) : "");
        fEtaj.setPromptText("Etaj *");
        TextField fPret = new TextField(existing != null ? String.valueOf(existing.getPretNoapte()) : "");
        fPret.setPromptText("Preț/noapte MDL *");
        ComboBox<String> cbTip = new ComboBox<>();
        cbTip.getItems().addAll("SIMPLA", "DUBLA", "APARTAMENT", "SUITE");
        if (existing != null) cbTip.setValue(existing.getTip().name());
        cbTip.setPromptText("Tip cameră *");
        CheckBox cbDisp = new CheckBox("Disponibilă");
        if (existing != null) cbDisp.setSelected(existing.isDisponibila());

        Label errLbl = new Label("");
        errLbl.setStyle("-fx-text-fill:#dc2626;");

        Button btnSave = new Button(existing == null ? "Adaugă" : "Salvează");
        btnSave.getStyleClass().add("btn-primary");
        Button btnCancel = new Button("Anulează");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> dialog.close());

        btnSave.setOnAction(e -> {
            if (fNumar.getText().isEmpty() || fPret.getText().isEmpty() || cbTip.getValue() == null) {
                errLbl.setText("Completați toate câmpurile obligatorii!");
                return;
            }
            try {
                int numar = Integer.parseInt(fNumar.getText().trim());
                double pret = Double.parseDouble(fPret.getText().trim());
                int etaj = fEtaj.getText().isEmpty() ? 0 : Integer.parseInt(fEtaj.getText().trim());
                if (pret < 0) { errLbl.setText("Prețul nu poate fi negativ!"); return; }
                try (Connection conn = DatabaseManager.connect()) {
                    if (existing == null) {
                        PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO camere(numar,tip,pret_noapte,disponibila,etaj) VALUES(?,?,?,?,?)");
                        ps.setInt(1, numar); ps.setString(2, cbTip.getValue());
                        ps.setDouble(3, pret); ps.setBoolean(4, cbDisp.isSelected());
                        ps.setInt(5, etaj); ps.executeUpdate();
                    } else {
                        PreparedStatement ps = conn.prepareStatement(
                            "UPDATE camere SET numar=?,tip=?,pret_noapte=?,disponibila=?,etaj=? WHERE id_camera=?");
                        ps.setInt(1, numar); ps.setString(2, cbTip.getValue());
                        ps.setDouble(3, pret); ps.setBoolean(4, cbDisp.isSelected());
                        ps.setInt(5, etaj); ps.setInt(6, existing.getIdCamera()); ps.executeUpdate();
                    }
                    dialog.close();
                    loadCamere();
                }
            } catch (NumberFormatException ex) {
                errLbl.setText("Număr sau preț invalid!");
            } catch (Exception ex) {
                errLbl.setText("Eroare BD: " + ex.getMessage());
            }
        });

        HBox buttons = new HBox(10, btnSave, btnCancel);
        form.getChildren().addAll(title, fNumar, cbTip, fEtaj, fPret, cbDisp, errLbl, buttons);
        Scene sc = new Scene(form);
        sc.getStylesheets().add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
        dialog.setScene(sc);
        dialog.showAndWait();
    }

    private void deleteCamera(Camera c) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
            "Ștergi camera " + c.getNumar() + "?");
        a.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try (Connection conn = DatabaseManager.connect()) {
                    PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM camere WHERE id_camera=?");
                    ps.setInt(1, c.getIdCamera());
                    ps.executeUpdate();
                    loadCamere();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
                }
            }
        });
    }
}
