package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.service.ExportService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.sql.*;

public class RapoarteController {

    @FXML private TextArea raportArea;

    private ExportService exportService = new ExportService();
    private String currentReport = "";

    @FXML
    public void raportClienti() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════╗\n");
        sb.append("║          RAPORT CLIENȚI HOTEL               ║\n");
        sb.append("╚══════════════════════════════════════════════╝\n\n");

        try (Connection conn = DatabaseManager.connect()) {
            if (conn == null) { sb.append("Eroare conexiune BD!"); return; }

            ResultSet rs = conn.prepareStatement(
                "SELECT COUNT(*) as total, AVG(nr_vizite) as avg_vizite, " +
                "MAX(nr_vizite) as max_vizite FROM clienti").executeQuery();
            if (rs.next()) {
                sb.append(String.format("Total clienți:        %d\n", rs.getInt("total")));
                sb.append(String.format("Vizite medii:         %.1f\n", rs.getDouble("avg_vizite")));
                sb.append(String.format("Max vizite un client: %d\n\n", rs.getInt("max_vizite")));
            }

            sb.append("─────────────────────────────────────────────\n");
            sb.append(String.format("%-5s %-20s %-25s %-8s\n", "ID", "Nume", "Email", "Vizite"));
            sb.append("─────────────────────────────────────────────\n");

            rs = conn.prepareStatement(
                "SELECT id_client, nume, prenume, email, nr_vizite FROM clienti ORDER BY nr_vizite DESC LIMIT 20")
                .executeQuery();
            while (rs.next()) {
                sb.append(String.format("%-5d %-20s %-25s %-8d\n",
                    rs.getInt("id_client"),
                    rs.getString("nume") + " " + rs.getString("prenume"),
                    rs.getString("email"),
                    rs.getInt("nr_vizite")));
            }
        } catch (Exception e) {
            sb.append("Eroare: ").append(e.getMessage());
        }

        currentReport = sb.toString();
        raportArea.setText(currentReport);
    }

    @FXML
    public void raportCamere() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════╗\n");
        sb.append("║          RAPORT CAMERE HOTEL                ║\n");
        sb.append("╚══════════════════════════════════════════════╝\n\n");

        try (Connection conn = DatabaseManager.connect()) {
            if (conn == null) { sb.append("Eroare conexiune BD!"); return; }

            ResultSet rs = conn.prepareStatement(
                "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN disponibila THEN 1 ELSE 0 END) as libere, " +
                "SUM(CASE WHEN NOT disponibila THEN 1 ELSE 0 END) as ocupate, " +
                "AVG(pret_noapte) as avg_pret FROM camere").executeQuery();
            if (rs.next()) {
                sb.append(String.format("Total camere:     %d\n", rs.getInt("total")));
                sb.append(String.format("Camere libere:    %d\n", rs.getInt("libere")));
                sb.append(String.format("Camere ocupate:   %d\n", rs.getInt("ocupate")));
                sb.append(String.format("Preț mediu/noapte: %.2f MDL\n\n", rs.getDouble("avg_pret")));
            }

            sb.append("─────────────────────────────────────────────\n");
            sb.append("Statistici pe tip:\n");
            rs = conn.prepareStatement(
                "SELECT tip, COUNT(*) as nr, AVG(pret_noapte) as avg_pret FROM camere GROUP BY tip")
                .executeQuery();
            while (rs.next()) {
                sb.append(String.format("  %-15s %3d camere  %.2f MDL/noapte\n",
                    rs.getString("tip"), rs.getInt("nr"), rs.getDouble("avg_pret")));
            }

            sb.append("\n─────────────────────────────────────────────\n");
            sb.append(String.format("%-5s %-8s %-15s %-6s %-12s %-10s\n",
                "ID","Număr","Tip","Etaj","Preț/noapte","Disponibil"));
            sb.append("─────────────────────────────────────────────\n");

            rs = conn.prepareStatement("SELECT * FROM camere ORDER BY numar").executeQuery();
            while (rs.next()) {
                sb.append(String.format("%-5d %-8d %-15s %-6d %-12.2f %-10s\n",
                    rs.getInt("id_camera"),
                    rs.getInt("numar"),
                    rs.getString("tip"),
                    rs.getInt("etaj"),
                    rs.getDouble("pret_noapte"),
                    rs.getBoolean("disponibila") ? "Da" : "Nu"));
            }
        } catch (Exception e) {
            sb.append("Eroare: ").append(e.getMessage());
        }

        currentReport = sb.toString();
        raportArea.setText(currentReport);
    }

    @FXML
    public void raportVenituri() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════╗\n");
        sb.append("║          RAPORT VENITURI HOTEL              ║\n");
        sb.append("╚══════════════════════════════════════════════╝\n\n");

        try (Connection conn = DatabaseManager.connect()) {
            if (conn == null) { sb.append("Eroare conexiune BD!"); return; }

            ResultSet rs = conn.prepareStatement(
                "SELECT COUNT(*) as total, " +
                "SUM(pret_total) as venit_total, " +
                "AVG(pret_total) as avg_pret, " +
                "SUM(CASE WHEN status='ACTIVA' THEN pret_total ELSE 0 END) as venit_activ " +
                "FROM rezervari").executeQuery();
            if (rs.next()) {
                sb.append(String.format("Total rezervări:      %d\n", rs.getInt("total")));
                sb.append(String.format("Venit total:          %.2f MDL\n", rs.getDouble("venit_total")));
                sb.append(String.format("Venit mediu/rezervare:%.2f MDL\n", rs.getDouble("avg_pret")));
                sb.append(String.format("Venit rezervări active:%.2f MDL\n\n", rs.getDouble("venit_activ")));
            }

            sb.append("─────────────────────────────────────────────\n");
            sb.append("Venituri pe tip cameră:\n");
            rs = conn.prepareStatement(
                "SELECT cam.tip, COUNT(*) as nr, SUM(r.pret_total) as venit " +
                "FROM rezervari r JOIN camere cam ON r.id_camera=cam.id_camera " +
                "GROUP BY cam.tip ORDER BY venit DESC").executeQuery();
            while (rs.next()) {
                sb.append(String.format("  %-15s  %3d rezervări  %.2f MDL\n",
                    rs.getString("tip"), rs.getInt("nr"), rs.getDouble("venit")));
            }

            sb.append("\n─────────────────────────────────────────────\n");
            sb.append("Top 10 rezervări după valoare:\n");
            rs = conn.prepareStatement(
                "SELECT r.id_rezervare, c.nume||' '||c.prenume as client, " +
                "cam.numar, r.data_check_in, r.data_check_out, r.status, r.pret_total " +
                "FROM rezervari r " +
                "JOIN clienti c ON r.id_client=c.id_client " +
                "JOIN camere cam ON r.id_camera=cam.id_camera " +
                "ORDER BY r.pret_total DESC LIMIT 10").executeQuery();
            while (rs.next()) {
                sb.append(String.format("  #%-4d %-22s Camera%-4d %s→%s [%s] %.2f MDL\n",
                    rs.getInt("id_rezervare"),
                    rs.getString("client"),
                    rs.getInt("numar"),
                    rs.getDate("data_check_in"),
                    rs.getDate("data_check_out"),
                    rs.getString("status"),
                    rs.getDouble("pret_total")));
            }
        } catch (Exception e) {
            sb.append("Eroare: ").append(e.getMessage());
        }

        currentReport = sb.toString();
        raportArea.setText(currentReport);
    }

    @FXML
    public void exportCSV() {
        if (currentReport.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Generați mai întâi un raport!").showAndWait();
            return;
        }
        exportService.exportCSV(currentReport);
        new Alert(Alert.AlertType.INFORMATION, "Raport exportat CSV cu succes!").showAndWait();
    }

    @FXML
    public void exportTXT() {
        if (currentReport.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Generați mai întâi un raport!").showAndWait();
            return;
        }
        exportService.exportTXT(currentReport);
        new Alert(Alert.AlertType.INFORMATION, "Raport exportat TXT cu succes!").showAndWait();
    }
}
