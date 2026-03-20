package org.ankush.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.ankush.exception.DataAccessException;

public class DatabaseConnection {
    private static final String DB_URL=System.getenv("DB_URL");
    private static final String DB_USER=System.getenv("DB_USER");
    private static final String DB_PASSWORD=System.getenv("DB_PASSWORD");

    static {
        try{
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Postgres driver not found", e);
        }
    }
    public static Connection getConnection() throws SQLException{
        if(!hasValidCredentials()) throw new SQLException("Invalid database credentials");
        return DriverManager.getConnection(DB_URL, DB_USER,DB_PASSWORD);
    }

    public static void initializeSchema() {
        if (!hasValidCredentials()) {
            return;
        }

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(loadSchemaSql());
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to initialize database schema", ex);
        }
    }

    private static boolean hasValidCredentials() {
        return DB_URL != null && !DB_URL.isBlank()
                && DB_USER != null && !DB_USER.isBlank()
                && DB_PASSWORD != null && !DB_PASSWORD.isBlank();
    }

    private static String loadSchemaSql() {
        Path schemaPath = Path.of("src", "main", "resources", "schema.sql");
        if (!Files.exists(schemaPath)) {
            throw new DataAccessException("schema.sql not found at path: " + schemaPath.toAbsolutePath(), null);
        }

        try {
            return Files.readString(schemaPath, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new DataAccessException("Failed to read schema.sql from file path", ex);
        }
    }
}
