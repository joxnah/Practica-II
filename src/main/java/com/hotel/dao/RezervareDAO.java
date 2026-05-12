package com.hotel.dao;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Rezervare;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RezervareDAO {

    public void addRezervare(
            Rezervare rezervare
    ) {

        String sql =
                "INSERT INTO rezervari(id_client, id_camera, data_check_in, data_check_out, status, pret_total) VALUES (?, ?, ?, ?, ?, ?)";

        try {

            Connection conn =
                    DatabaseManager.connect();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setInt(
                    1,
                    rezervare.getIdClient()
            );

            ps.setInt(
                    2,
                    rezervare.getIdCamera()
            );

            ps.setDate(
                    3,
                    rezervare.getDataCheckIn()
            );

            ps.setDate(
                    4,
                    rezervare.getDataCheckOut()
            );

            ps.setString(
                    5,
                    rezervare.getStatus().name()
            );

            ps.setDouble(
                    6,
                    rezervare.getPretTotal()
            );

            ps.executeUpdate();

            ps.close();

            conn.close();

            System.out.println(
                    "Rezervare adaugata!"
            );

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }
}