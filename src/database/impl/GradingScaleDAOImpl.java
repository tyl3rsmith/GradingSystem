package database.impl;

import database.DatabaseConnection;
import database.GradingScaleDAO;
import model.GradeBoundary;
import model.GradingScale;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements GradingScaleDAO to retrieve a course's grading scale
 * from the database and convert its grade boundaries into a GradingScale.
 */

public class GradingScaleDAOImpl implements GradingScaleDAO {

    @Override
    public GradingScale findByCourse(int courseId) throws SQLException {
        // grab the grading scale from the given course id, ordered from highest to lowest
        String sql = "SELECT letter, min_percent FROM grading_scale "
                + "WHERE course_id = ? ORDER BY min_percent DESC";

        List<GradeBoundary> rows = new ArrayList<>();

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new GradeBoundary(rs.getString("letter"), rs.getDouble("min_percent")));
                }
            }
        }
        return rows.isEmpty() ? null : new GradingScale(rows);
    }
}