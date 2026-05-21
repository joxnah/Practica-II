package com.hotel.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class DatabaseManager {

  private static final String URL =
      "jdbc:postgresql://ep-plain-pine-ab76tdie-pooler.eu-west-2.aws.neon.tech/neondb?sslmode=require&connectTimeout=10&socketTimeout=30&tcpKeepAlive=true";

  private static final String USER = "neondb_owner";

  private static final String PASSWORD = "npg_dvS7LXoGP6Fz";

  private DatabaseManager() {}

  static Connection openConnection() throws SQLException {
    return DriverManager.getConnection(URL, USER, PASSWORD);
  }

  public static Connection connect() {

    try {

      return openConnection();

    } catch (SQLException e) {

      System.err.println("Eroare conectare BD: " + e.getMessage());
    }

    return null;
  }

  public static ConnectionTestResult testConnection() {
    long startedAt = System.currentTimeMillis();

    try (Connection connection = openConnection();
        PreparedStatement statement = connection.prepareStatement("SELECT version()");
        ResultSet resultSet = statement.executeQuery()) {

      String version = resultSet.next() ? resultSet.getString(1) : "PostgreSQL";
      long durationMs = System.currentTimeMillis() - startedAt;
      return ConnectionTestResult.success(version, durationMs);
    } catch (SQLException e) {
      long durationMs = System.currentTimeMillis() - startedAt;
      return ConnectionTestResult.failure(e.getMessage(), durationMs);
    }
  }

  public static final class ConnectionTestResult {
    private final boolean success;
    private final String message;
    private final long durationMs;

    private ConnectionTestResult(boolean success, String message, long durationMs) {
      this.success = success;
      this.message = message;
      this.durationMs = durationMs;
    }

    public static ConnectionTestResult success(String message, long durationMs) {
      return new ConnectionTestResult(true, message, durationMs);
    }

    public static ConnectionTestResult failure(String message, long durationMs) {
      return new ConnectionTestResult(false, message, durationMs);
    }

    public boolean isSuccess() {
      return success;
    }

    public String getMessage() {
      return message;
    }

    public long getDurationMs() {
      return durationMs;
    }
  }
}
