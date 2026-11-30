package com.qshield.database;

import com.qshield.util.AppConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Manages SQLite JDBC connections and non-destructive schema initialization.
 *
 * <p>Every connection enables SQLite foreign key constraints and a busy timeout
 * so related tables stay consistent across concurrent UI updates.</p>
 */
public class DatabaseManager {

    private static final String SCHEMA_RESOURCE = "/database/schema.sql";

    private final Path databasePath;
    private final String jdbcUrl;

    public DatabaseManager() {
        this(AppConfig.getDatabasePath());
    }

    public DatabaseManager(Path databasePath) {
        this.databasePath = databasePath;
        this.jdbcUrl = "jdbc:sqlite:" + databasePath.toAbsolutePath();
    }

    public Path getDatabasePath() {
        return databasePath;
    }

    /**
     * Ensures the parent directory exists and executes the idempotent SQLite schema script.
     */
    public void initialize() {
        try {
            Path parent = databasePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to create database directory for: " + databasePath, e);
        }

        String schemaSql = loadSchemaSql();
        String[] statements = schemaSql.split(";");
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String raw : statements) {
                String sql = stripLeadingComments(raw).trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to initialize SQLite schema", e);
        }
    }

    /**
     * Opens a configured JDBC connection to the SQLite database.
     *
     * @return open {@link Connection} with foreign keys enabled
     * @throws SQLException if SQLite cannot open the database file
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        }
        return connection;
    }

    private String loadSchemaSql() {
        try (InputStream stream = getClass().getResourceAsStream(SCHEMA_RESOURCE)) {
            if (stream == null) {
                throw new DataAccessException("Missing database schema resource: " + SCHEMA_RESOURCE);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to read schema resource: " + SCHEMA_RESOURCE, e);
        }
    }

    private static String stripLeadingComments(String sql) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : sql.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        return cleaned.toString();
    }
}
