package database.impl;

import database.DatabaseConnection;
import database.ScoreDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ScoreDAOImpl implements ScoreDAO {

    @Override
    public AssignmentInfo findAssignment(int courseId, String assignmentName) {
        String sql = "SELECT a.id, a.name, t.name AS type_name, a.max_points FROM assignment a "
                + "JOIN assignment_type t ON t.id = a.type_id "
                + "WHERE a.course_id = ? AND LOWER(a.name) = LOWER(?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                ps.setString(2, assignmentName);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    double max = rs.getDouble("max_points");
                    Double maxPoints = rs.wasNull() ? null : max;
                    return new AssignmentInfo(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("type_name"),
                            maxPoints
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while looking up assignment: " + e.getMessage(), e
            );
        }
    }

    @Override
    public void saveScore(
            int courseId,
            String studentId,
            int assignmentId,
            Double points
    ) {
        String sql = "INSERT INTO score (course_id, student_id, assignment_id, points) "
                + "VALUES (?, ?, ?, ?) "
                + "ON CONFLICT(student_id, assignment_id) "
                + "DO UPDATE SET points = excluded.points";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                ps.setString(2, studentId);
                ps.setInt(3, assignmentId);
                if (points == null) {
                    ps.setNull(4, Types.REAL);
                } else {
                    ps.setDouble(4, points);
                }
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while saving score: " + e.getMessage(), e
            );
        }
    }

    @Override
    public List<ScoreEntry> getScores(int courseId) {
        String sql = "SELECT student_id, assignment_id, points "
                + "FROM score WHERE course_id = ?";
        List<ScoreEntry> scores = new ArrayList<>();

        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        double pointsValue = rs.getDouble("points");
                        Double points = rs.wasNull() ? null : pointsValue;

                        scores.add(new ScoreEntry(
                                rs.getString("student_id"),
                                rs.getInt("assignment_id"),
                                points
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while loading scores: " + e.getMessage(), e
            );
        }

        return scores;
    }

    @Override
    public int countScores(int courseId) {
        String sql = "SELECT COUNT(*) FROM score WHERE course_id = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database error while counting scores: " + e.getMessage(), e
            );
        }
    }
}
