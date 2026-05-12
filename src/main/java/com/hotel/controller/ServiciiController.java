package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Serviciu;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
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

public class ServiciiController {

    @FXML private TableView<Serviciu> tableServicii;
    @FXML private TableColumn<Serviciu,Integer> colId;
    @FXML private TableColumn<Serviciu,String> colDenumire;
    @FXML private TableColumn<Serviciu,Double> colPret;
    @FXML private TableColumn<Serviciu,Void> colActiuni;

    private ObservableList<Serviciu> servicii = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().getIdServiciu()).asObject());
        colDenumire.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDenumire()));
        colPret.setCellValueFactory(cd -> new SimpleDoubleProperty(cd.getValue().getPret()).asObject());

        colPret.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f MDL", v));
            }
        });

        addActiuniColumn();
        tableServicii.setItems(servicii);
        loadServicii();
    }

    private void addActiuniColumn() {
        colActiuni.setCellFactory(col -> new TableCell<>() {
            Button btnEdit = new Button("Edit");
            Button btnDel  = new Button("Șterge");
            HBox box = new HBox(6, btnEdit, btnDel);
            {
                btnEdit.getStyleClass().addAll("btn-warning", "btn-sm");
                btnDel.getStyleClass().addAll("btn-danger", "btn-sm");
                btnEdit.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e -> deleteServiciu(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadServicii() {
        servicii.clear();
        try (Connection conn = DatabaseManager.connect()) {
            if (conn == null) return;
            ResultSet rs = conn.prepareStatement(
                "SELECT * FROM servicii ORDER BY id_serviciu").executeQuery();
            while (rs.next()) {
                servicii.add(new Serviciu(
                    rs.getInt("id_serviciu"),
                    rs.getString("denumire"),
                    rs.getDouble("pret")
                ));
            }
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void addServiciu() {
        showDialog(null);
    }

    private void showDialog(Serviciu existing) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(existing == null ? "Adaugă serviciu" : "Editează serviciu");

        VBox form = new VBox(14);
        form.setPadding(new Insets(24));
        form.setPrefWidth(360);

        Label title = new Label(existing == null ? "Serviciu nou" : "Editează serviciu");
        title.setStyle("-fx-font-size:18px;-fx-font-weight:bold;");

        TextField fDen  = new TextField(existing != null ? existing.getDenumire() : "");
        fDen.setPromptText("Denumire serviciu *");
        TextField fPret = new TextField(existing != null ? String.valueOf(existing.getPret()) : "");
        fPret.setPromptText("Preț MDL *");

        Label errLbl = new Label("");
        errLbl.setStyle("-fx-text-fill:#dc2626;");

        Button btnSave = new Button(existing == null ? "Adaugă" : "Salvează");
        btnSave.getStyleClass().add("btn-primary");
        Button btnCancel = new Button("Anulează");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> dialog.close());

        btnSave.setOnAction(e -> {
            if (fDen.getText().trim().isEmpty() || fPret.getText().trim().isEmpty()) {
                errLbl.setText("Completați toate câmpurile!"); return;
            }
            try {
                double pret = Double.parseDouble(fPret.getText().trim());
                if (pret < 0) { errLbl.setText("Prețul nu poate fi negativ!"); return; }
                try (Connection conn = DatabaseManager.connect()) {
                    if (existing == null) {
                        PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO servicii(denumire,pret) VALUES(?,?)");
                        ps.setString(1, fDen.getText().trim());
                        ps.setDouble(2, pret);
                        ps.executeUpdate();
                    } else {
                        PreparedStatement ps = conn.prepareStatement(
                            "UPDATE servicii SET denumire=?,pret=? WHERE id_serviciu=?");
                        ps.setString(1, fDen.getText().trim());
                        ps.setDouble(2, pret);
                        ps.setInt(3, existing.getIdServiciu());
                        ps.executeUpdate();
                    }
                    dialog.close();
                    loadServicii();
                }
            } catch (NumberFormatException ex) {
                errLbl.setText("Preț invalid!");
            } catch (Exception ex) {
                errLbl.setText("Eroare BD: " + ex.getMessage());
            }
        });

        HBox buttons = new HBox(10, btnSave, btnCancel);
        form.getChildren().addAll(title, fDen, fPret, errLbl, buttons);
        Scene sc = new Scene(form);
        sc.getStylesheets().add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
        dialog.setScene(sc);
        dialog.showAndWait();
    }

    private void deleteServiciu(Serviciu s) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Ștergi serviciul: " + s.getDenumire() + "?");
        a.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try (Connection conn = DatabaseManager.connect()) {
                    PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM servicii WHERE id_serviciu=?");
                    ps.setInt(1, s.getIdServiciu());
                    ps.executeUpdate();
                    loadServicii();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
                }
            }
        });
    }
}
