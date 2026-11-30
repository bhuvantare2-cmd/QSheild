package com.qshield.database;

/**
 * Unchecked exception wrapping SQLite/JDBC persistence failures with clear context.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
