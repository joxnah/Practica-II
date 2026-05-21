package com.hotel.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public final class ConnectionPool {

  private static final int SIZE = 5;
  private static final int VALIDATION_TIMEOUT_SECONDS = 2;

  private static final BlockingQueue<Connection> pool = new ArrayBlockingQueue<>(SIZE);
  private static volatile boolean initialized = false;

  private ConnectionPool() {}

  public static synchronized void init() {
    if (initialized) {
      return;
    }

    try {
      for (int i = 0; i < SIZE; i++) {
        pool.offer(DatabaseManager.openConnection());
      }
      initialized = true;
    } catch (SQLException e) {
      initialized = false;
      System.err.println("Eroare initializare pool BD: " + e.getMessage());
    }
  }

  public static Connection get() {
    if (!initialized) {
      init();
    }

    try {
      Connection connection = pool.poll();
      if (isUsable(connection)) {
        return connection;
      }

      closeQuietly(connection);
      return DatabaseManager.openConnection();
    } catch (SQLException e) {
      System.err.println("Eroare obtinere conexiune BD: " + e.getMessage());
      return null;
    }
  }

  public static void release(Connection connection) {
    if (connection == null) {
      return;
    }

    try {
      if (isUsable(connection) && pool.offer(connection)) {
        return;
      }
    } catch (SQLException ignored) {
      // Invalid connections are closed below and replaced on the next get().
    }

    closeQuietly(connection);
  }

  public static DatabaseManager.ConnectionTestResult testConnection() {
    return DatabaseManager.testConnection();
  }

  private static boolean isUsable(Connection connection) throws SQLException {
    return connection != null
        && !connection.isClosed()
        && connection.isValid(VALIDATION_TIMEOUT_SECONDS);
  }

  private static void closeQuietly(Connection connection) {
    if (connection == null) {
      return;
    }

    try {
      connection.close();
    } catch (SQLException ignored) {
    }
  }
}
