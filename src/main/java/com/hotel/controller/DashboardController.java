package com.hotel.controller;

import com.hotel.db.ConnectionPool;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class DashboardController {

  @FXML private Label lblClienti;
  @FXML private Label lblCamereLibere;
  @FXML private Label lblRezervariActive;
  @FXML private Label lblVenit;
  @FXML private Label lblCheckIn;
  @FXML private Label lblCheckOut;
  @FXML private Label lblTopServiciu;
  @FXML private TableView<ActivityRow> tableActivitate;

  private MainDashboardController mainDashboardController;

  @FXML
  public void initialize() {
    setupActivitateTable();
    loadDashboardData();
  }

  public void setMainDashboardController(MainDashboardController mainDashboardController) {
    this.mainDashboardController = mainDashboardController;
  }

  public void refresh() {
    loadDashboardData();
  }

  @FXML
  public void goToRapoarte() {
    if (mainDashboardController != null) {
      mainDashboardController.showRapoarte();
    }
  }

  private void setupActivitateTable() {
    tableActivitate
        .getColumns()
        .setAll(
            column(tableActivitate, "Status", ActivityRow::status, 0.18),
            column(tableActivitate, "Client", ActivityRow::client, 0.34),
            column(tableActivitate, "Camera", ActivityRow::camera, 0.18),
            column(tableActivitate, "Check-in", ActivityRow::checkIn, 0.30));
    tableActivitate.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    tableActivitate.setPlaceholder(new javafx.scene.control.Label("Nu exista activitate recenta."));
  }

  private <T> TableColumn<T, String> column(TableView<T> table, String title, Function<T, String> mapper, double widthPercent) {
    TableColumn<T, String> column = new TableColumn<>(title);
    column.setCellValueFactory(data -> new ReadOnlyStringWrapper(mapper.apply(data.getValue())));
    column.prefWidthProperty().bind(table.widthProperty().multiply(widthPercent));
    return column;
  }

  private void loadDashboardData() {
    Connection connection = ConnectionPool.get();
    try {
      LocalDate today = LocalDate.now();
      lblClienti.setText(count(connection, "SELECT COUNT(*) FROM clienti"));
      lblCamereLibere.setText(
          count(connection, "SELECT COUNT(*) FROM camere WHERE disponibila = true"));
      lblRezervariActive.setText(
          count(connection, "SELECT COUNT(*) FROM rezervari WHERE status = 'ACTIVA'"));
      lblVenit.setText(money(connection, "SELECT COALESCE(SUM(pret_total), 0) FROM rezervari"));
      lblCheckIn.setText(
          countForDate(connection, "SELECT COUNT(*) FROM rezervari WHERE data_check_in = ?", today)
              + " check-in azi");
      lblCheckOut.setText(
          countForDate(connection, "SELECT COUNT(*) FROM rezervari WHERE data_check_out = ?", today)
              + " check-out azi");
      lblTopServiciu.setText("Top serviciu: " + topService(connection));

      loadActivitate(connection);
    } finally {
      ConnectionPool.release(connection);
    }
  }

  private String count(Connection connection, String sql) {
    try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
      return rs.next() ? String.valueOf(rs.getLong(1)) : "0";
    } catch (Exception e) {
      return "-";
    }
  }

  private String countForDate(Connection connection, String sql, LocalDate date) {
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setDate(1, java.sql.Date.valueOf(date));
      try (ResultSet rs = statement.executeQuery()) {
        return rs.next() ? String.valueOf(rs.getLong(1)) : "0";
      }
    } catch (Exception e) {
      return "-";
    }
  }

  private String money(Connection connection, String sql) {
    try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
      return rs.next() ? String.format("%,.0f MDL", rs.getDouble(1)) : "0 MDL";
    } catch (Exception e) {
      return "- MDL";
    }
  }

  private String topService(Connection connection) {
    try (PreparedStatement statement =
            connection.prepareStatement(
                "SELECT s.denumire FROM rezervare_servicii rs "
                    + "JOIN servicii s ON rs.id_serviciu = s.id_serviciu "
                    + "GROUP BY s.denumire ORDER BY COUNT(*) DESC LIMIT 1");
        ResultSet rs = statement.executeQuery()) {
      return rs.next() ? rs.getString(1) : "-";
    } catch (Exception e) {
      return "-";
    }
  }

  private void loadActivitate(Connection connection) {
    ObservableList<ActivityRow> rows = FXCollections.observableArrayList();

    try (PreparedStatement statement =
            connection.prepareStatement(
                "SELECT cl.nume || ' ' || cl.prenume AS client, cam.numar, r.data_check_in, r.status "
                    + "FROM rezervari r "
                    + "JOIN clienti cl ON r.id_client = cl.id_client "
                    + "JOIN camere cam ON r.id_camera = cam.id_camera "
                    + "ORDER BY r.id_rezervare DESC LIMIT 12");
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        rows.add(
            new ActivityRow(
                statusLabel(rs.getString("status")),
                rs.getString("client"),
                "Camera " + rs.getInt("numar"),
                String.valueOf(rs.getDate("data_check_in"))));
      }
    } catch (Exception e) {
      rows.add(new ActivityRow("Eroare", e.getMessage(), "-", "-"));
    }

    tableActivitate.setItems(rows);
  }

  private String statusLabel(String status) {
    if ("ACTIVA".equals(status)) {
      return "Activa";
    }
    if ("FINALIZATA".equals(status)) {
      return "Finalizata";
    }
    return "Anulata";
  }

  public record ActivityRow(String status, String client, String camera, String checkIn) {}
}
