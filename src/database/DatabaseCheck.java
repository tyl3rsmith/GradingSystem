package database;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Standalone check that the SQLite connection works. Not part of the app.
 *
 * Run from the GradingSystem folder:
 *   javac -d out $(find src -name "*.java")
 *   java -cp "out:lib/*" database.DatabaseCheck
 */
public class DatabaseCheck {

    public static void main(String[] args) {
        System.out.println("Checking SQLite connection...");
        System.out.println("Database file: " + Path.of("data", "grading.db").toAbsolutePath());

        try {
            Connection conn = DatabaseConnection.getConnection();
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("[ok] Connected (" + meta.getDriverName() + " " + meta.getDriverVersion() + ")");

            try (Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("PRAGMA foreign_keys")) {
                    rs.next();
                    System.out.println(rs.getInt(1) == 1
                            ? "[ok] Foreign keys are on"
                            : "[!!] Foreign keys are OFF");
                }

                System.out.println("[ok] Tables:");
                try (ResultSet rs = st.executeQuery(
                        "SELECT name FROM sqlite_master WHERE type = 'table' "
                                + "AND name NOT LIKE 'sqlite_%' ORDER BY name")) {
                    int count = 0;
                    while (rs.next()) {
                        System.out.println("       - " + rs.getString(1));
                        count++;
                    }
                    if (count != 8) {
                        System.out.println("[!!] Expected 8 tables, found " + count);
                    }
                }

                try (ResultSet rs = st.executeQuery(
                        "SELECT first_name, last_name, username FROM professor ORDER BY id")) {
                    System.out.println("[ok] Professor accounts:");
                    while (rs.next()) {
                        System.out.println("       - " + rs.getString(1) + " " + rs.getString(2)
                                + " (username: " + rs.getString(3) + ")");
                    }
                }

                try (ResultSet rs = st.executeQuery(
                        "SELECT * FROM professor")) {
                    while (rs.next()){
                        System.out.println("id: " + rs.getInt(1) +
                                            "\nfirst name: " + rs.getString(2) +
                                            "\nlast_name: " + rs.getString(3) +
                                            "\nusername: " + rs.getString(4) +
                                            "\npassword: " + rs.getString(5));
                    }
                }
            }

            System.out.println("\nSQLite is working.");
        } catch (SQLException e) {
            System.out.println("\n[FAILED] " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Cause: " + e.getCause());
            }
            System.exit(1);
        } finally {
            DatabaseConnection.close();
        }
    }
}
