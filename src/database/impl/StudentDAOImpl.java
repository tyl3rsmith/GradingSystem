package database.impl;

import database.DatabaseConnection;
import database.StudentDAO;
import model.Enrollment;
import model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implements StudentDAO to manage student records and course enrollments.
 * Handles saving student information, enrolling and deactivating students,
 * retrieving rosters and enrollment records, and managing student notes.
 * All database operations are performed using SQLite.
 */

public class StudentDAOImpl implements StudentDAO {

    @Override
    public void saveStudent(Student student) {
        String sql = "INSERT INTO student (student_id, name, email) VALUES (?, ?, ?) "
                + "ON CONFLICT(student_id) DO UPDATE SET "
                + "name = COALESCE(excluded.name, student.name), "
                + "email = COALESCE(excluded.email, student.email)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, student.getStudentId());
                ps.setString(2, blankToNull(student.getName()));
                ps.setString(3, blankToNull(student.getEmail()));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error while saving student: " + e.getMessage(), e);
        }
    }

    @Override
    public void enroll(int courseId, String studentId) {
        String sql = "INSERT INTO enrollment (course_id, student_id, active) VALUES (?, ?, 1) "
                + "ON CONFLICT(course_id, student_id) DO UPDATE SET active = 1";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                ps.setString(2, studentId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error while enrolling student: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> getRoster(int courseId) {
        String sql = "SELECT s.student_id, s.name, s.email FROM student s "
                + "JOIN enrollment e ON e.student_id = s.student_id "
                + "WHERE e.course_id = ? AND e.active = 1 ORDER BY s.student_id";
        List<Student> roster = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        roster.add(new Student(rs.getString("student_id"), rs.getString("name"), rs.getString("email")));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error while loading roster: " + e.getMessage(), e);
        }
        return roster;
    }

    @Override
    public Map<String, String> getRosterNotes(int courseId) {
        String sql = "SELECT student_id, notes FROM enrollment "
                + "WHERE course_id = ? AND active = 1";
        Map<String, String> notesByStudentId = new HashMap<>();

        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        notesByStudentId.put(
                                rs.getString("student_id"),
                                rs.getString("notes")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while loading student notes: "
                            + e.getMessage(),
                    e
            );
        }
        return notesByStudentId;
    }

    @Override
    public void updateRosterNote(int courseId, String studentId, String note) {
        String sql = "UPDATE enrollment SET notes = ? "
                + "WHERE course_id = ? AND student_id = ? AND active = 1";
        String normalizedNote = note == null || note.isBlank() ? null : note;

        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, normalizedNote);
                ps.setInt(2, courseId);
                ps.setString(3, studentId);
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException(
                            "That student is not in this class roster."
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while saving student note: "
                            + e.getMessage(),
                    e
            );
        }
    }


    @Override
    public List<Enrollment> getAllEnrollments(int courseId) {
        String sql = """
        SELECT s.student_id, s.name, s.email, e.notes, e.active
        FROM enrollment e
        JOIN student s ON e.student_id = s.student_id
        WHERE e.course_id = ?
        ORDER BY s.student_id
        """;

        List<Enrollment> enrollments = new ArrayList<>();

        try {
            Connection conn = DatabaseConnection.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Student student = new Student(
                                rs.getString("student_id"),
                                rs.getString("name"),
                                rs.getString("email")
                        );

                        Enrollment enrollment = new Enrollment(
                                student,
                                rs.getString("notes"),
                                Map.of() // this method retrieves enrollment information, not scores we can load separately
                        );

                        enrollment.setActive(rs.getBoolean("active"));
                        enrollments.add(enrollment);
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error while loading enrollments: " + e.getMessage(), e);
        }

        return enrollments;
    }

    @Override
    public void deactivateEnrollment(int courseId, String studentId) {
        String sql = """
        UPDATE enrollment
        SET active = 0
        WHERE course_id = ? AND student_id = ?
        """;

        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                ps.setString(2, studentId);

                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new SQLException("Enrollment not found for student " + studentId);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error while deactivating enrollment: " + e.getMessage(), e);
        }
    }


    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
