package database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the application's SQLite database connection.
 * Creates the database directory, establishes the connection,
 * enables foreign key constraints, and initializes the database schema.
 */

public class DatabaseConnection {

    private static final Path DB_DIR = Path.of("data");
    private static final String DB_URL = "jdbc:sqlite:" + DB_DIR.resolve("grading.db");

    private static Connection connection;

    private DatabaseConnection() {
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Files.createDirectories(DB_DIR);
            } catch (IOException e) {
                throw new SQLException("Could not create database folder: " + DB_DIR.toAbsolutePath(), e);
            }

            try {
                connection = DriverManager.getConnection(DB_URL);
            } catch (SQLException e) {
                if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
                    throw new SQLException("SQLite driver not found. Put sqlite-jdbc-<version>.jar in the "
                            + "lib/ folder and run with: java -cp \"out:lib/*\" ...", e);
                }
                throw e;
            }

            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }

            SchemaInitializer.initialize(connection);
        }
        return connection;
    }

    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                
            }
            connection = null;
        }
    }
    
}
