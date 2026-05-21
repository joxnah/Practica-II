package com.hotel.controller;

import com.hotel.db.ConnectionPool;
import com.hotel.service.ExportService;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class RapoarteController {

  @FXML private TextArea raportArea;

  private final ExportService exportService = new ExportService();
  private String currentReport = "";

  @FXML
  public void raportClienti() {
    StringBuilder sb = new StringBuilder();
    sb.append("RAPORT CLIENTI HOTEL\n");
    sb.append("====================\n\n");

    Connection connection = ConnectionPool.get();
    try {
      try (PreparedStatement statement =
              connection.prepareStatement(
                  "SELECT COUNT(*) tot, ROUND(AVG(nr_vizite), 1) avg, MAX(nr_vizite) mx FROM clienti");
          ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          sb.append(String.format("Total clienti:          %s\n", rs.getLong("tot")));
          sb.append(String.format("Vizite medii/client:    %s\n", rs.getString("avg")));
          sb.append(String.format("Max vizite un client:   %d\n\n", rs.getInt("mx")));
        }
      }

      sb.append(String.format("%-5s %-24s %-30s %s\n", "ID", "Nume complet", "Email", "Vizite"));
      sb.append("--------------------------------------------------------------------------\n");

      try (PreparedStatement statement =
              connection.prepareStatement(
                  "SELECT id_client, nume, prenume, email, nr_vizite FROM clienti ORDER BY nr_vizite DESC LIMIT 25");
          ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          sb.append(
              String.format(
                  "%-5d %-24s %-30s %d\n",
                  rs.getInt("id_client"),
                  rs.getString("nume") + " " + rs.getString("prenume"),
                  rs.getString("email"),
                  rs.getInt("nr_vizite")));
        }
      }
    } catch (Exception e) {
      sb.append("Eroare: ").append(e.getMessage());
    } finally {
      ConnectionPool.release(connection);
    }

    setReport(sb.toString());
  }

  @FXML
  public void raportCamere() {
    StringBuilder sb = new StringBuilder();
    sb.append("RAPORT CAMERE HOTEL\n");
    sb.append("===================\n\n");

    Connection connection = ConnectionPool.get();
    try {
      try (PreparedStatement statement =
              connection.prepareStatement(
                  "SELECT COUNT(*) tot, SUM(CASE WHEN disponibila THEN 1 ELSE 0 END) lib, "
                      + "SUM(CASE WHEN NOT disponibila THEN 1 ELSE 0 END) ocp, "
                      + "ROUND(AVG(pret_noapte), 2) avg FROM camere");
          ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          sb.append(String.format("Total camere:       %d\n", rs.getInt("tot")));
          sb.append(String.format("Camere libere:      %d\n", rs.getInt("lib")));
          sb.append(String.format("Camere ocupate:     %d\n", rs.getInt("ocp")));
          sb.append(String.format("Pret mediu/noapte:  %.2f MDL\n\n", rs.getDouble("avg")));
        }
      }

      sb.append("Statistici pe tip:\n");
      try (PreparedStatement statement =
              connection.prepareStatement(
                  "SELECT tip, COUNT(*) nr, ROUND(AVG(pret_noapte), 0) avg FROM camere GROUP BY tip ORDER BY avg DESC");
          ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          sb.append(
              String.format(
                  "  %-14s %2d camere  %.0f MDL/noapte\n",
                  rs.getString("tip"), rs.getInt("nr"), rs.getDouble("avg")));
        }
      }

      sb.append("\n");
      sb.append(
          String.format(
              "%-5s %-8s %-14s %-6s %-14s %s\n", "ID", "Nr.", "Tip", "Etaj", "Pret", "Liber"));
      sb.append("--------------------------------------------------------------------------\n");

      try (PreparedStatement statement =
              connection.prepareStatement("SELECT * FROM camere ORDER BY numar");
          ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          sb.append(
              String.format(
                  "%-5d %-8d %-14s %-6d %-14.0f %s\n",
                  rs.getInt("id_camera"),
                  rs.getInt("numar"),
                  rs.getString("tip"),
                  rs.getInt("etaj"),
                  rs.getDouble("pret_noapte"),
                  rs.getBoolean("disponibila") ? "Da" : "Nu"));
        }
      }
    } catch (Exception e) {
      sb.append("Eroare: ").append(e.getMessage());
    } finally {
      ConnectionPool.release(connection);
    }

    setReport(sb.toString());
  }

  @FXML
  public void raportVenituri() {
    StringBuilder sb = new StringBuilder();
    sb.append("RAPORT VENITURI HOTEL\n");
    sb.append("=====================\n\n");

    Connection connection = ConnectionPool.get();
    try {
      try (PreparedStatement statement =
              connection.prepareStatement(
                  "SELECT COUNT(*) tot, SUM(pret_total) total, ROUND(AVG(pret_total), 0) avg, "
                      + "SUM(CASE WHEN status = 'ACTIVA' THEN pret_total ELSE 0 END) activ FROM rezervari");
          ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          sb.append(String.format("Total rezervari:           %d\n", rs.getInt("tot")));
          sb.append(String.format("Venit total:               %,.2f MDL\n", rs.getDouble("total")));
          sb.append(String.format("Venit mediu/rezervare:     %,.0f MDL\n", rs.getDouble("avg")));
          sb.append(
              String.format("Venit rezervari active:    %,.2f MDL\n\n", rs.getDouble("activ")));
        }
      }

      sb.append("Venituri pe tip camera:\n");
      try (PreparedStatement statement =
              connection.prepareStatement(
                  "SELECT cam.tip, COUNT(*) nr, SUM(r.pret_total) venit FROM rezervari r "
                      + "JOIN camere cam ON r.id_camera = cam.id_camera GROUP BY cam.tip ORDER BY venit DESC");
          ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          sb.append(
              String.format(
                  "  %-14s %3d rezervari  %,.2f MDL\n",
                  rs.getString("tip"), rs.getInt("nr"), rs.getDouble("venit")));
        }
      }

      sb.append("\nTop 10 rezervari dupa valoare:\n");
      try (PreparedStatement statement =
              connection.prepareStatement(
                  "SELECT r.id_rezervare, cl.nume || ' ' || cl.prenume client, cam.numar, "
                      + "r.data_check_in, r.data_check_out, r.status, r.pret_total "
                      + "FROM rezervari r JOIN clienti cl ON r.id_client = cl.id_client "
                      + "JOIN camere cam ON r.id_camera = cam.id_camera ORDER BY r.pret_total DESC LIMIT 10");
          ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          sb.append(
              String.format(
                  "  #%-4d %-24s Camera %-4d %s - %s [%-10s] %,.0f MDL\n",
                  rs.getInt("id_rezervare"),
                  rs.getString("client"),
                  rs.getInt("numar"),
                  rs.getDate("data_check_in"),
                  rs.getDate("data_check_out"),
                  rs.getString("status"),
                  rs.getDouble("pret_total")));
        }
      }
    } catch (Exception e) {
      sb.append("Eroare: ").append(e.getMessage());
    } finally {
      ConnectionPool.release(connection);
    }

    setReport(sb.toString());
  }

  @FXML
  public void exportCSV() {
    exportReport("csv", "Fisier CSV", "*.csv");
  }

  @FXML
  public void exportTXT() {
    exportReport("txt", "Fisier text", "*.txt");
  }

  private void exportReport(String extension, String description, String pattern) {
    if (currentReport.isBlank()) {
      warn("Generati mai intai un raport.");
      return;
    }

    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Salveaza raportul");
    fileChooser.setInitialFileName(defaultFileName(extension));
    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(description, pattern));

    Window window = raportArea.getScene() != null ? raportArea.getScene().getWindow() : null;
    File file = fileChooser.showSaveDialog(window);
    if (file == null) {
      return;
    }

    file = ensureExtension(file, extension);

    try {
      exportService.export(currentReport, file);
      info("Raport salvat in:\n" + file.getAbsolutePath());
    } catch (Exception e) {
      warn("Nu s-a putut salva raportul: " + e.getMessage());
    }
  }

  private String defaultFileName(String extension) {
    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    return "raport_" + timestamp + "." + extension;
  }

  private File ensureExtension(File file, String extension) {
    String path = file.getAbsolutePath();
    if (path.toLowerCase().endsWith("." + extension.toLowerCase())) {
      return file;
    }
    return new File(path + "." + extension);
  }

  private void setReport(String report) {
    currentReport = report;
    raportArea.setText(report);
  }

  private void warn(String message) {
    showAlert(Alert.AlertType.WARNING, "Atentie", message);
  }

  private void info(String message) {
    showAlert(Alert.AlertType.INFORMATION, "Confirmare export", message);
  }

  private void showAlert(Alert.AlertType type, String title, String message) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}
