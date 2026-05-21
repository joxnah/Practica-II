package com.hotel.controller;

import com.hotel.db.ConnectionPool;
import com.hotel.enums.TipCamera;
import com.hotel.model.Camera;
import java.sql.*;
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

public class CamereController {

  @FXML private TableView<Camera> tableCamere;
  @FXML private TableColumn<Camera, Integer> colId, colNumar, colEtaj;
  @FXML private TableColumn<Camera, String> colTip;
  @FXML private TableColumn<Camera, Double> colPret;
  @FXML private TableColumn<Camera, Boolean> colDisponibila;
  @FXML private TableColumn<Camera, Void> colActiuni;
  @FXML private ComboBox<String> comboTip, comboDisp;

  private final ObservableList<Camera> all = FXCollections.observableArrayList();
  private final ObservableList<Camera> filtered = FXCollections.observableArrayList();

  @FXML
  public void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("idCamera"));
    colNumar.setCellValueFactory(new PropertyValueFactory<>("numar"));
    colTip.setCellValueFactory(
        cd -> new javafx.beans.property.SimpleStringProperty(cd.getValue().getTip().name()));
    colEtaj.setCellValueFactory(new PropertyValueFactory<>("etaj"));
    colPret.setCellValueFactory(new PropertyValueFactory<>("pretNoapte"));
    colDisponibila.setCellValueFactory(new PropertyValueFactory<>("disponibila"));

    colPret.setCellFactory(
        col ->
            new TableCell<>() {
              @Override
              protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.0f MDL", v));
              }
            });

    colDisponibila.setCellFactory(
        col ->
            new TableCell<>() {
              @Override
              protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                  setGraphic(null);
                  return;
                }
                Label b = new Label(v ? "✓ Da" : "✗ Nu");
                b.getStyleClass().add(v ? "badge-active" : "badge-cancelled");
                setGraphic(b);
                setText(null);
              }
            });

    addActiuniColumn();

    comboTip.getItems().addAll("Toate", "SIMPLA", "DUBLA", "APARTAMENT", "SUITE");
    comboDisp.getItems().addAll("Toate", "Disponibilă", "Ocupată");
    comboTip.setValue("Toate");
    comboDisp.setValue("Toate");

    // Auto-filter on combo change
    comboTip.valueProperty().addListener((obs, o, n) -> applyFilter());
    comboDisp.valueProperty().addListener((obs, o, n) -> applyFilter());

    tableCamere.setItems(filtered);
    loadCamere();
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
                btnDel.setOnAction(e -> deleteCamera(getTableView().getItems().get(getIndex())));
              }

              @Override
              protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
              }
            });
  }

  private void loadCamere() {
    all.clear();
    Connection c = ConnectionPool.get();
    try {
      ResultSet rs = c.prepareStatement("SELECT * FROM camere ORDER BY numar").executeQuery();
      while (rs.next()) {
        all.add(
            new Camera(
                rs.getInt("id_camera"),
                rs.getInt("numar"),
                TipCamera.valueOf(rs.getString("tip")),
                rs.getDouble("pret_noapte"),
                rs.getBoolean("disponibila"),
                rs.getInt("etaj")));
      }
    } catch (Exception e) {
      new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
    } finally {
      ConnectionPool.release(c);
    }
    applyFilter();
  }

  private void applyFilter() {
    String tip = comboTip.getValue();
    String disp = comboDisp.getValue();
    filtered.clear();
    for (Camera cam : all) {
      boolean ok = true;
      if (tip != null && !tip.equals("Toate") && !cam.getTip().name().equals(tip)) ok = false;
      if (disp != null && disp.equals("Disponibilă") && !cam.isDisponibila()) ok = false;
      if (disp != null && disp.equals("Ocupată") && cam.isDisponibila()) ok = false;
      if (ok) filtered.add(cam);
    }
  }

  @FXML
  public void filterCamere() {
    applyFilter();
  } // kept for FXML compat

  @FXML
  public void addCamera() {
    showDialog(null);
  }

  private void showDialog(Camera ex) {
    Stage dlg = new Stage();
    dlg.initModality(Modality.APPLICATION_MODAL);
    dlg.setTitle(ex == null ? "Cameră nouă" : "Editează camera " + (ex.getNumar()));
    dlg.setResizable(false);

    VBox root = new VBox(16);
    root.setPadding(new Insets(28));
    root.setPrefWidth(380);
    root.setStyle("-fx-background-color:white;");

    Label title = new Label(ex == null ? "➕  Cameră nouă" : "✏  Camera " + ex.getNumar());
    title.setStyle("-fx-font-size:19px;-fx-font-weight:bold;-fx-text-fill:#0f172a;");

    GridPane grid = new GridPane();
    grid.setHgap(14);
    grid.setVgap(10);
    ColumnConstraints c1 = new ColumnConstraints(100);
    ColumnConstraints c2 = new ColumnConstraints();
    c2.setHgrow(Priority.ALWAYS);
    grid.getColumnConstraints().addAll(c1, c2);

    TextField fNumar = tf(ex != null ? String.valueOf(ex.getNumar()) : "");
    TextField fEtaj = tf(ex != null ? String.valueOf(ex.getEtaj()) : "");
    TextField fPret = tf(ex != null ? String.valueOf((int) ex.getPretNoapte()) : "");
    ComboBox<String> cbTip = new ComboBox<>();
    cbTip.getItems().addAll("SIMPLA", "DUBLA", "APARTAMENT", "SUITE");
    cbTip.setValue(ex != null ? ex.getTip().name() : "DUBLA");
    cbTip.setMaxWidth(Double.MAX_VALUE);
    CheckBox cbDisp = new CheckBox("Disponibilă");
    cbDisp.setSelected(ex == null || ex.isDisponibila());

    grid.addRow(0, lbl("Număr *"), fNumar);
    grid.addRow(1, lbl("Tip *"), cbTip);
    grid.addRow(2, lbl("Etaj"), fEtaj);
    grid.addRow(3, lbl("Preț/noapte *"), fPret);
    grid.addRow(4, new Label(""), cbDisp);

    Label err = new Label("");
    err.setStyle("-fx-text-fill:#ef4444;-fx-font-size:12px;");

    Button btnSave = new Button(ex == null ? "💾  Adaugă" : "✔  Salvează");
    btnSave.getStyleClass().add("btn-primary");
    btnSave.setPrefWidth(180);
    Button btnCancel = new Button("Anulează");
    btnCancel.getStyleClass().add("btn-secondary");
    btnCancel.setOnAction(e -> dlg.close());

    btnSave.setOnAction(
        e -> {
          if (fNumar.getText().isBlank() || fPret.getText().isBlank()) {
            err.setText("Completați câmpurile obligatorii!");
            return;
          }
          try {
            int numar = Integer.parseInt(fNumar.getText().trim());
            double pret = Double.parseDouble(fPret.getText().trim());
            int etaj = fEtaj.getText().isBlank() ? 0 : Integer.parseInt(fEtaj.getText().trim());
            if (pret < 0) {
              err.setText("Prețul nu poate fi negativ!");
              return;
            }
            Connection c = ConnectionPool.get();
            try {
              if (ex == null) {
                PreparedStatement ps =
                    c.prepareStatement(
                        "INSERT INTO camere(numar,tip,pret_noapte,disponibila,etaj) VALUES(?,?,?,?,?)");
                ps.setInt(1, numar);
                ps.setString(2, cbTip.getValue());
                ps.setDouble(3, pret);
                ps.setBoolean(4, cbDisp.isSelected());
                ps.setInt(5, etaj);
                ps.executeUpdate();
              } else {
                PreparedStatement ps =
                    c.prepareStatement(
                        "UPDATE camere SET numar=?,tip=?,pret_noapte=?,disponibila=?,etaj=? WHERE id_camera=?");
                ps.setInt(1, numar);
                ps.setString(2, cbTip.getValue());
                ps.setDouble(3, pret);
                ps.setBoolean(4, cbDisp.isSelected());
                ps.setInt(5, etaj);
                ps.setInt(6, ex.getIdCamera());
                ps.executeUpdate();
              }
              dlg.close();
              loadCamere();
            } finally {
              ConnectionPool.release(c);
            }
          } catch (NumberFormatException ex2) {
            err.setText("Număr sau preț invalid!");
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

  private void deleteCamera(Camera cam) {
    Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Ștergi camera " + cam.getNumar() + "?");
    a.showAndWait()
        .ifPresent(
            r -> {
              if (r == ButtonType.OK) {
                Connection c = ConnectionPool.get();
                try {
                  c.prepareStatement("DELETE FROM camere WHERE id_camera=" + cam.getIdCamera())
                      .executeUpdate();
                  loadCamere();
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
