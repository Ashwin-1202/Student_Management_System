package com.sms.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton DatabaseConnection class.
 * Manages JDBC connection to MySQL with auto-reconnect support.
 */
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());

    // ── Connection config ─────────────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "student_management_system";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Winv#1202";          // change as needed
    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false"
        + "&serverTimezone=Asia/Kolkata"
        + "&allowPublicKeyRetrieval=true"
        + "&useUnicode=true"
        + "&characterEncoding=UTF-8"
        + "&autoReconnect=true";

    private static DatabaseConnection instance;
    private Connection connection;

    // ── Constructor ────────────────────────────────────────────────────────────
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            LOGGER.info("Database connection established successfully.");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found.", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to database: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the singleton instance, creating it if necessary.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Returns an active Connection, reconnecting if needed.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                LOGGER.info("Re-establishing database connection…");
                instance = new DatabaseConnection();
                return instance.connection;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Connection check failed, reconnecting.", e);
            instance = new DatabaseConnection();
            return instance.connection;
        }
        return connection;
    }

    /**
     * Closes the connection and resets the singleton.
     */
    public static void closeConnection() {
        if (instance != null) {
            try {
                if (instance.connection != null && !instance.connection.isClosed()) {
                    instance.connection.close();
                    LOGGER.info("Database connection closed.");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing connection.", e);
            } finally {
                instance = null;
            }
        }
    }

    /**
     * Quick connectivity test — returns true when the DB is reachable.
     */
    public static boolean testConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection c = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
                return c != null && !c.isClosed();
            }
        } catch (Exception e) {
            return false;
        }
    }
}
