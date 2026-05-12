package com.hotel.dao;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ClientDAO {

    public void addClient(Client client) {

        String sql =
                "INSERT INTO clienti(nume, prenume, email, telefon, data_nasterii, nr_vizite) VALUES (?, ?, ?, ?, ?, ?)";

        try {

            Connection conn =
                    DatabaseManager.connect();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setString(1, client.getNume());

            ps.setString(2, client.getPrenume());

            ps.setString(3, client.getEmail());

            ps.setString(4, client.getTelefon());

            ps.setDate(5, client.getDataNasterii());

            ps.setInt(6, client.getNrVizite());

            ps.executeUpdate();

            ps.close();

            conn.close();

            System.out.println(
                    "Client adaugat!"
            );

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }

    public void getAllClients() {

        String sql =
                "SELECT * FROM clienti ORDER BY id_client";

        try {

            Connection conn =
                    DatabaseManager.connect();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                System.out.println(

                        rs.getInt("id_client")
                                + " "

                                + rs.getString("nume")
                                + " "

                                + rs.getString("prenume")
                                + " "

                                + rs.getString("email")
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

    public void deleteClient(
            int id
    ) {

        String sql =
                "DELETE FROM clienti WHERE id_client = ?";

        try {

            Connection conn =
                    DatabaseManager.connect();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setInt(1, id);

            ps.executeUpdate();

            ps.close();

            conn.close();

            System.out.println(
                    "Client sters!"
            );

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }
}