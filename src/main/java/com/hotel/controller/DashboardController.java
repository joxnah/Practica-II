package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.sql.Connection;
import java.sql.ResultSet;
import java.time.LocalDate;

public class DashboardController {

    @FXML private Label lblClienti, lblCamereLibere, lblRezervariActive, lblVenit;
    @FXML private Label lblCheckIn, lblCheckOut, lblTopServiciu;
    @FXML private ListView<String> listActivitate;

    @FXML
    public void initialize() {
        // Each stat uses its own connection — avoids ResultSet cursor issues with PostgreSQL
        lblClienti.setText(        queryLong("SELECT COUNT(*) FROM clienti") + "");
        lblCamereLibere.setText(   queryLong("SELECT COUNT(*) FROM camere WHERE disponibila = true") + "");
        lblRezervariActive.setText(queryLong("SELECT COUNT(*) FROM rezervari WHERE status = 'ACTIVA'") + "");

        double venit = queryDouble("SELECT COALESCE(SUM(pret_total),0) FROM rezervari");
        lblVenit.setText(String.format("%,.0f MDL", venit));

        String today = LocalDate.now().toString();
        long ci = queryLong("SELECT COUNT(*) FROM rezervari WHERE data_check_in  = '" + today + "'");
        long co = queryLong("SELECT COUNT(*) FROM rezervari WHERE data_check_out = '" + today + "'");
        lblCheckIn.setText("• " + ci + " check-in azi");
        lblCheckOut.setText("• " + co + " check-out azi");

        loadTopServiciu();
        loadActivitate();
    }

    private long queryLong(String sql) {
        try (Connection c = DatabaseManager.connect()) {
            if (c == null) return 0;
            ResultSet rs = c.prepareStatement(sql).executeQuery();
            return rs.next() ? rs.getLong(1) : 0;
        } catch (Exception e) { return 0; }
    }

    private double queryDouble(String sql) {
        try (Connection c = DatabaseManager.connect()) {
            if (c == null) return 0;
            ResultSet rs = c.prepareStatement(sql).executeQuery();
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (Exception e) { return 0; }
    }

    private void loadTopServiciu() {
        try (Connection c = DatabaseManager.connect()) {
            if (c == null) return;
            ResultSet rs = c.prepareStatement(
                "SELECT s.denumire, COUNT(*) cnt FROM rezervare_servicii rs " +
                "JOIN servicii s ON rs.id_serviciu=s.id_serviciu " +
                "GROUP BY s.denumire ORDER BY cnt DESC LIMIT 1").executeQuery();
            lblTopServiciu.setText(rs.next()
                ? "• Top serviciu: " + rs.getString(1)
                : "• Top serviciu: —");
        } catch (Exception e) {
            lblTopServiciu.setText("• Top serviciu: —");
        }
    }

    private void loadActivitate() {
        try (Connection c = DatabaseManager.connect()) {
            if (c == null) return;
            ResultSet rs = c.prepareStatement(
                "SELECT c.nume||' '||c.prenume AS client, cam.numar, " +
                "r.data_check_in, r.status " +
                "FROM rezervari r " +
                "JOIN clienti c   ON r.id_client  = c.id_client " +
                "JOIN camere  cam ON r.id_camera  = cam.id_camera " +
                "ORDER BY r.id_rezervare DESC LIMIT 12").executeQuery();

            while (rs.next()) {
                String status = rs.getString("status");
                String icon   = "ACTIVA".equals(status)     ? "🟢" :
                                "FINALIZATA".equals(status) ? "✅" : "🔴";
                listActivitate.getItems().add(
                    icon + "  " + rs.getString("client") +
                    "  —  Camera " + rs.getInt("numar") +
                    "  ·  " + rs.getDate("data_check_in") +
                    "  [" + status + "]");
            }

            if (listActivitate.getItems().isEmpty())
                listActivitate.getItems().add("Nu există activitate recentă.");

        } catch (Exception e) {
            listActivitate.getItems().add("Eroare: " + e.getMessage());
        }
    }

    @FXML public void goToRapoarte() {}
}
