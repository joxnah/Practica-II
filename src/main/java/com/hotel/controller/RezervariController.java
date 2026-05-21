package com.hotel.controller;

import com.hotel.db.ConnectionPool;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

public class RezervariController {

  @FXML private TableView<String[]> tableRezervari;
  @FXML private TableColumn<String[], String> colClient;
  @FXML private TableColumn<String[], String> colCamera;
  @FXML private TableColumn<String[], String> colPerioad;
  @FXML private TableColumn<String[], String> colStatus;
  @FXML private TableColumn<String[], String> colTotal;
  @FXML private TableColumn<String[], Void> colActiuni;
  @FXML private TextField filterField;
  @FXML private ComboBox<String> filterAct;

  private final ObservableList<String[]> all = FXCollections.observableArrayList();
  private final ObservableList<String[]> filtered = FXCollections.observableArrayList();

  @FXML
  public void initialize() {
    colClient.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue()[0]));
    colCamera.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue()[1]));
    colPerioad.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue()[2]));
    colStatus.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue()[3]));
    colTotal.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue()[4]));

    colStatus.setCellFactory(
        col ->
            new TableCell<>() {
              @Override
              protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                  setGraphic(null);
                  setText(null);
                  return;
                }

                Label badge = new Label(value);
                badge
                    .getStyleClass()
                    .add(
                        "ACTIVA".equals(value)
                            ? "badge-active"
                            : "ANULATA".equals(value) ? "badge-cancelled" : "badge-done");
                setGraphic(badge);
                setText(null);
              }
            });

    addActiuniColumn();

    filterAct.getItems().addAll("Toate", "ACTIVA", "ANULATA", "FINALIZATA");
    filterAct.setValue("Toate");
    filterField.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
    filterAct.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());

    tableRezervari.setItems(filtered);
    loadRezervari();
  }

  private void addActiuniColumn() {
    colActiuni.setCellFactory(
        col ->
            new TableCell<>() {
              final Button btnFin = new Button("Final");
              final Button btnAnn = new Button("Anuleaza");
              final HBox box = new HBox(6, btnFin, btnAnn);

              {
                btnFin.getStyleClass().addAll("btn-success", "btn-sm");
                btnAnn.getStyleClass().addAll("btn-danger", "btn-sm");
                btnFin.setOnAction(
                    e -> changeStatus(getTableView().getItems().get(getIndex()), "FINALIZATA"));
                btnAnn.setOnAction(
                    e -> changeStatus(getTableView().getItems().get(getIndex()), "ANULATA"));
              }

              @Override
              protected void updateItem(Void value, boolean empty) {
                super.updateItem(value, empty);
                if (empty) {
                  setGraphic(null);
                  return;
                }

                String status = getTableView().getItems().get(getIndex())[3];
                btnFin.setDisable(!"ACTIVA".equals(status));
                btnAnn.setDisable(!"ACTIVA".equals(status));
                setGraphic(box);
              }
            });
  }

  private void loadRezervari() {
    all.clear();

    Connection connection = ConnectionPool.get();
    try (PreparedStatement statement =
            connection.prepareStatement(
                "SELECT r.id_rezervare, cl.nume || ' ' || cl.prenume AS client, "
                    + "cam.numar, r.data_check_in, r.data_check_out, r.status, r.pret_total "
                    + "FROM rezervari r "
                    + "JOIN clienti cl ON r.id_client = cl.id_client "
                    + "JOIN camere cam ON r.id_camera = cam.id_camera "
                    + "ORDER BY r.id_rezervare DESC");
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        all.add(
            new String[] {
              rs.getString("client"),
              "Camera " + rs.getInt("numar"),
              rs.getDate("data_check_in") + " -> " + rs.getDate("data_check_out"),
              rs.getString("status"),
              formatMoney(rs.getDouble("pret_total")) + " MDL",
              String.valueOf(rs.getInt("id_rezervare"))
            });
      }
    } catch (Exception e) {
      new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
    } finally {
      ConnectionPool.release(connection);
    }

    applyFilter();
  }

  private void applyFilter() {
    String text = filterField.getText() == null ? "" : filterField.getText().toLowerCase();
    String status = filterAct.getValue();
    filtered.clear();

    for (String[] row : all) {
      boolean matchesText = text.isBlank() || row[0].toLowerCase().contains(text);
      boolean matchesStatus = status == null || "Toate".equals(status) || row[3].equals(status);
      if (matchesText && matchesStatus) {
        filtered.add(row);
      }
    }
  }

  @FXML
  public void filterRezervari() {
    applyFilter();
  }

  private void changeStatus(String[] row, String newStatus) {
    int id = Integer.parseInt(row[5]);
    String message =
        "FINALIZATA".equals(newStatus)
            ? "Marchezi rezervarea #" + id + " ca FINALIZATA?"
            : "Anulezi rezervarea #" + id + "?";

    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
    alert
        .showAndWait()
        .ifPresent(
            result -> {
              if (result != ButtonType.OK) {
                return;
              }

              Connection connection = ConnectionPool.get();
              try {
                try (PreparedStatement statement =
                    connection.prepareStatement(
                        "UPDATE rezervari SET status = ? WHERE id_rezervare = ?")) {
                  statement.setString(1, newStatus);
                  statement.setInt(2, id);
                  statement.executeUpdate();
                }

                if ("FINALIZATA".equals(newStatus) || "ANULATA".equals(newStatus)) {
                  try (PreparedStatement statement =
                      connection.prepareStatement(
                          "UPDATE camere SET disponibila = true WHERE id_camera = "
                              + "(SELECT id_camera FROM rezervari WHERE id_rezervare = ?)")) {
                    statement.setInt(1, id);
                    statement.executeUpdate();
                  }

                  if ("FINALIZATA".equals(newStatus)) {
                    try (PreparedStatement statement =
                        connection.prepareStatement(
                            "UPDATE clienti SET nr_vizite = nr_vizite + 1 WHERE id_client = "
                                + "(SELECT id_client FROM rezervari WHERE id_rezervare = ?)")) {
                      statement.setInt(1, id);
                      statement.executeUpdate();
                    }
                  }
                }

                loadRezervari();
              } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Eroare: " + e.getMessage()).showAndWait();
              } finally {
                ConnectionPool.release(connection);
              }
            });
  }

  @FXML
  public void addRezervare() {
    Stage dialog = new Stage();
    dialog.initModality(Modality.APPLICATION_MODAL);
    dialog.setTitle("Rezervare noua");
    dialog.setResizable(false);

    Window owner = tableRezervari.getScene() != null ? tableRezervari.getScene().getWindow() : null;
    if (owner != null) {
      dialog.initOwner(owner);
    }

    VBox root = new VBox(18);
    root.setPadding(new Insets(28, 30, 24, 30));
    root.setPrefWidth(440);
    root.getStyleClass().addAll("dialog-root", "reservation-dialog");

    Label symbol = new Label("+");
    symbol.getStyleClass().add("reservation-title-symbol");
    Label title = new Label("Rezervare noua");
    title.getStyleClass().add("dialog-title");
    HBox titleRow = new HBox(10, symbol, title);
    titleRow.setAlignment(Pos.CENTER_LEFT);

    ComboBox<String> cbClient = new ComboBox<>();
    cbClient.setPromptText("Selecteaza client");
    styleDialogControl(cbClient);

    ComboBox<String> cbCamera = new ComboBox<>();
    cbCamera.setPromptText("Selecteaza camera disponibila");
    styleDialogControl(cbCamera);
    configureCameraDisplay(cbCamera);

    DatePicker dpIn = new DatePicker();
    dpIn.setPromptText("Check-in");
    configureDatePicker(dpIn);

    DatePicker dpOut = new DatePicker();
    dpOut.setPromptText("Check-out");
    configureDatePicker(dpOut);

    Label lblPret = new Label("Total estimat: -");
    lblPret.getStyleClass().add("reservation-total");
    lblPret.setWrapText(true);

    loadClients(cbClient);
    loadAvailableRooms(cbCamera);

    Runnable computePrice =
        () -> {
          if (cbCamera.getValue() != null
              && dpIn.getValue() != null
              && dpOut.getValue() != null
              && dpOut.getValue().isAfter(dpIn.getValue())) {
            String[] parts = cbCamera.getValue().split("\\|\\|\\|");
            double pricePerNight = Double.parseDouble(parts[2]);
            long nights = ChronoUnit.DAYS.between(dpIn.getValue(), dpOut.getValue());
            double total = pricePerNight * nights;
            lblPret.setText(
                "Total estimat: "
                    + formatMoney(total)
                    + " MDL ("
                    + nights
                    + " nopti x "
                    + formatMoney(pricePerNight)
                    + " MDL)");
          } else {
            lblPret.setText("Total estimat: -");
          }
        };
    cbCamera.valueProperty().addListener((obs, oldValue, newValue) -> computePrice.run());
    dpIn.valueProperty().addListener((obs, oldValue, newValue) -> computePrice.run());
    dpOut.valueProperty().addListener((obs, oldValue, newValue) -> computePrice.run());

    Label error = new Label("");
    error.getStyleClass().add("error-message");
    error.setMinHeight(18);

    Button btnSave = new Button("Adauga rezervare");
    btnSave.getStyleClass().addAll("btn-primary", "dialog-main-button");
    btnSave.setDefaultButton(true);

    Button btnCancel = new Button("Anuleaza");
    btnCancel.getStyleClass().addAll("btn-secondary", "dialog-cancel-button");
    btnCancel.setCancelButton(true);
    btnCancel.setOnAction(e -> dialog.close());

    btnSave.setOnAction(
        e -> {
          if (cbClient.getValue() == null
              || cbCamera.getValue() == null
              || dpIn.getValue() == null
              || dpOut.getValue() == null) {
            error.setText("Completeaza toate campurile.");
            return;
          }
          if (!dpOut.getValue().isAfter(dpIn.getValue())) {
            error.setText("Check-out trebuie sa fie dupa check-in.");
            return;
          }

          String[] parts = cbCamera.getValue().split("\\|\\|\\|");
          int idCamera = Integer.parseInt(parts[0]);
          double pricePerNight = Double.parseDouble(parts[2]);
          int idClient = Integer.parseInt(cbClient.getValue().split(" - ")[0]);
          long nights = ChronoUnit.DAYS.between(dpIn.getValue(), dpOut.getValue());
          double total = pricePerNight * nights;

          Connection connection = ConnectionPool.get();
          try {
            try (PreparedStatement statement =
                connection.prepareStatement(
                    "INSERT INTO rezervari(id_client, id_camera, data_check_in, data_check_out, status, pret_total) "
                        + "VALUES(?, ?, ?, ?, 'ACTIVA', ?)")) {
              statement.setInt(1, idClient);
              statement.setInt(2, idCamera);
              statement.setDate(3, Date.valueOf(dpIn.getValue()));
              statement.setDate(4, Date.valueOf(dpOut.getValue()));
              statement.setDouble(5, total);
              statement.executeUpdate();
            }

            try (PreparedStatement statement =
                connection.prepareStatement(
                    "UPDATE camere SET disponibila = false WHERE id_camera = ?")) {
              statement.setInt(1, idCamera);
              statement.executeUpdate();
            }

            dialog.close();
            loadRezervari();
          } catch (Exception ex) {
            error.setText("Eroare BD: " + ex.getMessage());
          } finally {
            ConnectionPool.release(connection);
          }
        });

    GridPane grid = new GridPane();
    grid.setHgap(16);
    grid.setVgap(12);
    grid.getStyleClass().add("reservation-grid");
    ColumnConstraints labels = new ColumnConstraints(108);
    ColumnConstraints controls = new ColumnConstraints();
    controls.setHgrow(Priority.ALWAYS);
    grid.getColumnConstraints().addAll(labels, controls);
    grid.addRow(0, formLabel("Client *"), cbClient);
    grid.addRow(1, formLabel("Camera *"), cbCamera);
    grid.addRow(2, formLabel("Check-in *"), dpIn);
    grid.addRow(3, formLabel("Check-out *"), dpOut);
    grid.add(lblPret, 1, 4);

    HBox actions = new HBox(10, btnSave, btnCancel);
    actions.setAlignment(Pos.CENTER_LEFT);
    actions.getStyleClass().add("dialog-actions");

    root.getChildren().addAll(titleRow, new Separator(), grid, error, actions);
    Scene scene = new Scene(root);
    scene
        .getStylesheets()
        .add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
    dialog.setScene(scene);
    dialog.showAndWait();
  }

  private void loadClients(ComboBox<String> comboBox) {
    Connection connection = ConnectionPool.get();
    try (PreparedStatement statement =
            connection.prepareStatement(
                "SELECT id_client, nume || ' ' || prenume AS client FROM clienti ORDER BY nume");
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        comboBox.getItems().add(rs.getInt("id_client") + " - " + rs.getString("client"));
      }
    } catch (Exception ignored) {
      // The error label handles validation; an empty combo is enough here.
    } finally {
      ConnectionPool.release(connection);
    }
  }

  private void loadAvailableRooms(ComboBox<String> comboBox) {
    Connection connection = ConnectionPool.get();
    try (PreparedStatement statement =
            connection.prepareStatement(
                "SELECT id_camera, numar, tip, pret_noapte FROM camere WHERE disponibila = true ORDER BY numar");
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        String display =
            "Camera "
                + rs.getInt("numar")
                + " ("
                + rs.getString("tip")
                + ") - "
                + formatMoney(rs.getDouble("pret_noapte"))
                + " MDL/noapte";
        comboBox
            .getItems()
            .add(rs.getInt("id_camera") + "|||" + display + "|||" + rs.getDouble("pret_noapte"));
      }
    } catch (Exception ignored) {
      // The error label handles validation; an empty combo is enough here.
    } finally {
      ConnectionPool.release(connection);
    }
  }

  private void configureCameraDisplay(ComboBox<String> comboBox) {
    comboBox.setCellFactory(
        list ->
            new ListCell<>() {
              @Override
              protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : cameraDisplayText(item));
              }
            });
    comboBox.setButtonCell(
        new ListCell<>() {
          @Override
          protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? null : cameraDisplayText(item));
          }
        });
  }

  private String cameraDisplayText(String value) {
    String[] parts = value.split("\\|\\|\\|");
    return parts.length > 1 ? parts[1] : value;
  }

  private void configureDatePicker(DatePicker picker) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    picker.setConverter(
        new StringConverter<>() {
          @Override
          public String toString(LocalDate date) {
            return date == null ? "" : formatter.format(date);
          }

          @Override
          public LocalDate fromString(String text) {
            return text == null || text.isBlank() ? null : LocalDate.parse(text, formatter);
          }
        });
    styleDialogControl(picker);
  }

  private void styleDialogControl(Control control) {
    control.setMaxWidth(Double.MAX_VALUE);
    control.getStyleClass().add("dialog-control");
  }

  private Label formLabel(String text) {
    Label label = new Label(text);
    label.getStyleClass().add("dialog-form-label");
    return label;
  }

  private String formatMoney(double value) {
    return String.format("%,.0f", value).replace(',', '.');
  }
}
