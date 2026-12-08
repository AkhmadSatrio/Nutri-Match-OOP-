package com.nutrimatch.exception;

/**
 * Custom exception thrown when database connection attempts to MySQL XAMPP fail,
 * or when an active connection is abruptly terminated.
 */
public class DatabaseConnectionException extends Exception {

    private static final long serialVersionUID = 1L;

    public DatabaseConnectionException(String message) {
        super(message);
    }

    public DatabaseConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
