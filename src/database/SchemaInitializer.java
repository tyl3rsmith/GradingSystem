package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes the SQLite database by creating the required tables,
 * updating the enrollment schema when needed, and creating a default
 * professor account if one does not already exist.
 */

public final class SchemaInitializer {

    public static final String DEFAULT_USERNAME = "username";
    public static final String DEFAULT_PASSWORD = "password";

    private static final String SCHEMA = """
            CREATE TABLE IF NOT EXISTS professor (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                first_name  TEXT NOT NULL,
                last_name   TEXT NOT NULL,
                username    TEXT NOT NULL UNIQUE,
                password    TEXT NOT NULL
            );

            CREATE TABLE IF NOT EXISTS course (
                id               INTEGER PRIMARY KEY AUTOINCREMENT,
                professor_id     INTEGER NOT NULL REFERENCES professor(id),
                name             TEXT NOT NULL,
                semester         TEXT NOT NULL,
                year             INTEGER NOT NULL,
                assignment_count INTEGER NOT NULL DEFAULT 0,
                weighting_mode   TEXT NOT NULL DEFAULT 'TYPE' CHECK (weighting_mode IN ('TYPE', 'ASSIGNMENT')),
                UNIQUE (name, semester, year)
            );

            CREATE TABLE IF NOT EXISTS student (
                student_id  TEXT PRIMARY KEY,
                name        TEXT,
                email       TEXT
            );

            CREATE TABLE IF NOT EXISTS enrollment (
                course_id   INTEGER NOT NULL REFERENCES course(id) ON DELETE CASCADE,
                student_id  TEXT NOT NULL REFERENCES student(student_id),
                active      INTEGER NOT NULL DEFAULT 1,
                notes       TEXT,
                PRIMARY KEY (course_id, student_id)
            );

            CREATE TABLE IF NOT EXISTS assignment_type (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                course_id   INTEGER NOT NULL REFERENCES course(id) ON DELETE CASCADE,
                name        TEXT NOT NULL,
                weight      REAL NOT NULL CHECK (weight >= 0 AND weight <= 1),
                UNIQUE (course_id, name)
            );

            CREATE TABLE IF NOT EXISTS assignment (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                course_id       INTEGER NOT NULL REFERENCES course(id) ON DELETE CASCADE,
                type_id         INTEGER NOT NULL REFERENCES assignment_type(id),
                parent_id       INTEGER REFERENCES assignment(id) ON DELETE CASCADE,
                name            TEXT NOT NULL,
                max_points      REAL CHECK (max_points IS NULL OR max_points > 0),
                weight_in_type  REAL NOT NULL DEFAULT 1 CHECK (weight_in_type >= 0),
                weight          REAL CHECK (weight IS NULL OR (weight >= 0 AND weight <= 1)),
                dropped         INTEGER NOT NULL DEFAULT 0,
                UNIQUE (course_id, name)
            );

            CREATE TABLE IF NOT EXISTS score (
                course_id       INTEGER NOT NULL,
                student_id      TEXT NOT NULL,
                assignment_id   INTEGER NOT NULL REFERENCES assignment(id) ON DELETE CASCADE,
                points          REAL,
                PRIMARY KEY (student_id, assignment_id),
                FOREIGN KEY (course_id, student_id)
                    REFERENCES enrollment(course_id, student_id) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS grading_scale (
                course_id    INTEGER NOT NULL REFERENCES course(id) ON DELETE CASCADE,
                letter       TEXT NOT NULL,
                min_percent  REAL NOT NULL,
                PRIMARY KEY (course_id, letter)
            );
            """;

    private SchemaInitializer() {
    }

    public static void initialize(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            for (String sql : SCHEMA.split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql);
                }
            }
        }

        ensureEnrollmentActiveColumn(conn);
        seedDefaultProfessor(conn);
    }

    private static void seedDefaultProfessor(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM professor")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insert = "INSERT INTO professor (first_name, last_name, username, password) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insert)) {
            ps.setString(1, "Demo");
            ps.setString(2, "Professor");
            ps.setString(3, DEFAULT_USERNAME);
            ps.setString(4, DEFAULT_PASSWORD);
            ps.executeUpdate();
        }
    }


    private static void ensureEnrollmentActiveColumn(Connection conn) throws SQLException {
        boolean columnExists = false;

        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("PRAGMA table_info(enrollment)")) {

            while (rs.next()) {
                if ("active".equalsIgnoreCase(rs.getString("name"))) {
                    columnExists = true;
                    break;
                }
            }
        }

        if (!columnExists) {
            try (Statement st = conn.createStatement()) {
                st.execute("""
                    ALTER TABLE enrollment
                    ADD COLUMN active INTEGER NOT NULL DEFAULT 1
                    """);
            }
        }
    }

}
