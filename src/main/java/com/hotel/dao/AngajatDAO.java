package com.hotel.dao;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Angajat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AngajatDAO {

    public void addAngajat(
            Angajat angajat
    ) {

        String sql =
                "INSERT INTO angajati(nume, prenume, functie, salariu, data_angajarii) VALUES (?, ?, ?, ?, ?)";

        try {

            Connection conn =
                    DatabaseManager.connect();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setString(1, angajat.getNume());

            ps.setString(2, angajat.getPrenume());

            ps.setString(3, angajat.getFunctie());

            ps.setDouble(4, angajat.getSalariu());

            ps.setDate(5, angajat.getDataAngajarii());

            ps.executeUpdate();

            ps.close();

            conn.close();

            System.out.println(
                    "Angajat adaugat!"
            );

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }

    public void getAllAngajati() {

        String sql =
                "SELECT * FROM angajati ORDER BY id_angajat";

        try {

            Connection conn =
                    DatabaseManager.connect();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                System.out.println(

                        rs.getInt("id_angajat")
                                + " "

                                + rs.getString("nume")
                                + " "

                                + rs.getString("functie")
                );
            }

            rs.close();

            ps.close();

            conn.close();

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }
}