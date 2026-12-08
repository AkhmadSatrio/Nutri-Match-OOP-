package com.nutrimatch.config;

import com.nutrimatch.exception.DatabaseConnectionException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton Pattern implementation for MySQL XAMPP JDBC database connection.
 * Guarantees a single active connection manager instance across the entire application lifecycle.
 */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_nutrimatch_pbo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static DatabaseConnection instance;
    private Connection connection;

    /**
     * Private constructor to prevent direct instantiation from other classes.
     */
    private DatabaseConnection() throws DatabaseConnectionException {
        try {
            // Load MySQL JDBC driver class
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (ClassNotFoundException e) {
            throw new DatabaseConnectionException("MySQL JDBC Driver not found: " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to connect to MySQL database at " + DB_URL + ": " + e.getMessage(), e);
        }
    }

    /**
     * Returns the singleton instance of DatabaseConnection.
     * Uses synchronized lazy initialization.
     *
     * @return the unique DatabaseConnection instance
     * @throws DatabaseConnectionException if connection initialization fails
     */
    public static synchronized DatabaseConnection getInstance() throws DatabaseConnectionException {
        if (instance == null || instance.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Provides the active SQL Connection object, reconnecting if closed.
     *
     * @return active java.sql.Connection instance
     * @throws DatabaseConnectionException if reconnecting fails
     */
    public Connection getConnection() throws DatabaseConnectionException {
        try {
            if (this.connection == null || this.connection.isClosed()) {
                this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to establish active MySQL connection: " + e.getMessage(), e);
        }
        return this.connection;
    }

    /**
     * Checks if the underlying JDBC connection is closed.
     *
     * @return true if closed or null, false otherwise
     */
    public boolean isClosed() {
        try {
            return this.connection == null || this.connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    /**
     * Safely closes the active database connection.
     */
    public void closeConnection() {
        if (this.connection != null) {
            try {
                if (!this.connection.isClosed()) {
                    this.connection.close();
                }
            } catch (SQLException ignored) {
                // Ignore silent closing errors during shutdown
            }
        }
    }
}
