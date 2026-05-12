package com.hotel.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseManager {

    private static final String URL =
            "jdbc:postgresql://ep-plain-pine-ab76tdie-pooler.eu-west-2.aws.neon.tech/neondb?sslmode=require";

    private static final String USER =
            "neondb_owner";

    private static final String PASSWORD =
            "npg_dvS7LXoGP6Fz";

    public static Connection connect() {

        try {

            return DriverManager.getConnection(
                    URL,
                    USER,
                    PASSWORD
            );

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

        return null;
    }
}

// mvn exec:java "-Dexec.mainClass=com.hotel.App"   