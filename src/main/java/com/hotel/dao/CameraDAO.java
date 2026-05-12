package com.hotel.dao;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Camera;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CameraDAO {

    public void getCamereDisponibile() {

        String sql =
                "SELECT * FROM camere WHERE disponibila = true";

        try {

            Connection conn =
                    DatabaseManager.connect();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                System.out.println(

                        rs.getInt("numar")
                                + " "

                                + rs.getString("tip")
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