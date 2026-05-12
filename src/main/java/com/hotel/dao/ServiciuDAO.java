package com.hotel.dao;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Serviciu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ServiciuDAO {

    public void addServiciu(Serviciu serviciu) {

        // Fara coloana 'descriere' - nu exista in modelul Serviciu
        String sql = "INSERT INTO servicii(denumire, pret) VALUES (?, ?)";

        try {
            Connection conn = DatabaseManager.connect();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, serviciu.getDenumire());
            ps.setDouble(2, serviciu.getPret());
            ps.executeUpdate();
            ps.close();
            conn.close();
            System.out.println("Serviciu adaugat!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void getAllServicii() {

        String sql = "SELECT * FROM servicii ORDER BY id_serviciu";

        try {
            Connection conn = DatabaseManager.connect();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println(
                    rs.getInt("id_serviciu") + " " +
                    rs.getString("denumire") + " " +
                    rs.getDouble("pret")
                );
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
