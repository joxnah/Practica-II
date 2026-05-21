package com.hotel.controller;

import com.hotel.db.ConnectionPool;
import com.hotel.model.Serviciu;
import java.sql.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ServiciiController {

  @FXML private TableView<Serviciu> tableServicii;
  @FXML private TableColumn<Serviciu, Integer> colId;
  @FXML private TableColumn<Serviciu, String> colDenumire;
  @FXML private TableColumn<Serviciu, Double> colPret;
  @FXML private TableColumn<Serviciu, Void> colActiuni;

  private final ObservableList<Serviciu> servicii = FXCollections.observableArrayList();

  @FXML
  public void initialize() {
    colId.setCellValueFactory(
        cd -> new SimpleIntegerProperty(cd.getValue().getIdServiciu()).asObject());
    colDenumire.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDenumire()));
    colPret.setCellValueFactory(cd -> new SimpleDoubleProperty(cd.getValue().getPret()).asObject());
    colPret.setCellFactory(
        col ->
            new TableCell<>() {
              @Override
              protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,.2f MDL", v));
              }
            });
    addActiuniColumn();
    tableServicii.setItems(servicii);
    loadServicii();
  }

  private void addActiuniColumn() {
    colActiuni.setCellFactory(
        col ->
            new TableCell<>() {
              final Button btnEdit = new Button("✏ Edit");
              final Button btnDel = new Button("🗑");
              final HBox box = new HBox(6, btnEdit, btnDel);

              {
                btnEdit.getStyleClass().addAll("btn-warning", "btn-sm");
                btnDel.getStyleClass().addAll("btn-danger", "btn-sm");
                btnEdit.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e -> deleteServiciu(getTableView().getItems().get(getIndex())));
              }

              @Override
              protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
              }
            });
  }

  private void loadServicii() {
    servicii.clear();
    Connection c = ConnectionPool.get();
    try {
      ResultSet rs =
          c.prepareStatement("SELECT * FROM servicii ORDER BY id_serviciu").executeQuery();
      while (rs.next())
        servicii.add(
            new Serviciu(rs.getInt("id_serviciu"), rs.getString("denumire"), rs.getDouble("pret")));
    } catch (Exception e) {
      new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
    } finally {
      ConnectionPool.release(c);
    }
  }

  @FXML
  public void addServiciu() {
    showDialog(null);
  }

  private void showDialog(Serviciu ex) {
    Stage dlg = new Stage();
    dlg.initModality(Modality.APPLICATION_MODAL);
    dlg.setTitle(ex == null ? "Serviciu nou" : "Editează serviciu");
    dlg.setResizable(false);

    VBox root = new VBox(16);
    root.setPadding(new Insets(28));
    root.setPrefWidth(360);
    root.setStyle("-fx-background-color:white;");

    Label title = new Label(ex == null ? "➕  Serviciu nou" : "✏  Editează serviciu");
    title.setStyle("-fx-font-size:19px;-fx-font-weight:bold;-fx-text-fill:#0f172a;");

    GridPane grid = new GridPane();
    grid.setHgap(14);
    grid.setVgap(10);
    ColumnConstraints c1 = new ColumnConstraints(100);
    ColumnConstraints c2 = new ColumnConstraints();
    c2.setHgrow(Priority.ALWAYS);
    grid.getColumnConstraints().addAll(c1, c2);

    TextField fDen = tf(ex != null ? ex.getDenumire() : "");
    TextField fPret = tf(ex != null ? String.valueOf((int) ex.getPret()) : "");
    grid.addRow(0, lbl("Denumire *"), fDen);
    grid.addRow(1, lbl("Preț MDL *"), fPret);

    Label err = new Label("");
    err.setStyle("-fx-text-fill:#ef4444;-fx-font-size:12px;");
    Button btnSave = new Button(ex == null ? "💾  Adaugă" : "✔  Salvează");
    btnSave.getStyleClass().add("btn-primary");
    btnSave.setPrefWidth(160);
    Button btnCancel = new Button("Anulează");
    btnCancel.getStyleClass().add("btn-secondary");
    btnCancel.setOnAction(e -> dlg.close());

    btnSave.setOnAction(
        e -> {
          if (fDen.getText().isBlank() || fPret.getText().isBlank()) {
            err.setText("Câmpurile sunt obligatorii!");
            return;
          }
          try {
            double pret = Double.parseDouble(fPret.getText().trim());
            if (pret < 0) {
              err.setText("Prețul nu poate fi negativ!");
              return;
            }
            Connection c = ConnectionPool.get();
            try {
              if (ex == null) {
                PreparedStatement ps =
                    c.prepareStatement("INSERT INTO servicii(denumire,pret) VALUES(?,?)");
                ps.setString(1, fDen.getText().trim());
                ps.setDouble(2, pret);
                ps.executeUpdate();
              } else {
                PreparedStatement ps =
                    c.prepareStatement("UPDATE servicii SET denumire=?,pret=? WHERE id_serviciu=?");
                ps.setString(1, fDen.getText().trim());
                ps.setDouble(2, pret);
                ps.setInt(3, ex.getIdServiciu());
                ps.executeUpdate();
              }
              dlg.close();
              loadServicii();
            } finally {
              ConnectionPool.release(c);
            }
          } catch (NumberFormatException ex2) {
            err.setText("Preț invalid!");
          } catch (Exception ex2) {
            err.setText("Eroare BD: " + ex2.getMessage());
          }
        });

    HBox btns = new HBox(10, btnSave, btnCancel);
    root.getChildren().addAll(title, new Separator(), grid, err, btns);
    Scene sc = new Scene(root);
    sc.getStylesheets().add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
    dlg.setScene(sc);
    dlg.showAndWait();
  }

  private void deleteServiciu(Serviciu s) {
    Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Ștergi serviciul: " + s.getDenumire() + "?");
    a.showAndWait()
        .ifPresent(
            r -> {
              if (r == ButtonType.OK) {
                Connection c = ConnectionPool.get();
                try {
                  c.prepareStatement("DELETE FROM servicii WHERE id_serviciu=" + s.getIdServiciu())
                      .executeUpdate();
                  loadServicii();
                } catch (Exception e) {
                  new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
                } finally {
                  ConnectionPool.release(c);
                }
              }
            });
  }

  private TextField tf(String v) {
    TextField t = new TextField(v);
    t.setMaxWidth(Double.MAX_VALUE);
    return t;
  }

  private Label lbl(String t) {
    Label l = new Label(t);
    l.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#475569;");
    return l;
  }
}
