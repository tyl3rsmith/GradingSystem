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

    @Override
    public void saveForCourse(int courseId, GradingScale scale) throws SQLException {
        Connection db = DatabaseConnection.getConnection();
        boolean originalAutoCommit = db.getAutoCommit(); // check if db is in auto-commit mode, if auto-commit is true, every SQL statement is committed automatically
        db.setAutoCommit(false); // commit changes manually, delete + inserts succeed or fail together
        try {
            // remove the old grading scale
            try (PreparedStatement del = db.prepareStatement(
                    "DELETE FROM grading_scale WHERE course_id = ?")) {
                del.setInt(1, courseId);
                del.executeUpdate();
            }

            // insert the new grading scale row by row
            try (PreparedStatement ins = db.prepareStatement(
                    "INSERT INTO grading_scale(course_id, letter, min_percent) VALUES (?, ?, ?)")) {
                for (GradeBoundary b : scale.getBoundaries()) {
                    ins.setInt(1, courseId);
                    ins.setString(2, b.letter());
                    ins.setDouble(3, b.minPercent());
                    ins.addBatch(); // instead of immediately executing each INSERT, this adds it to a batch of SQL operations they will be executed as a whole
                }
                ins.executeBatch(); // executes the accumulated INSERT statements
            }
            db.commit(); // delete + insert must fail or succeed together
        } catch (SQLException e) {
            db.rollback(); // if any error occurred undo this transaction
            throw e;
        } finally {
            db.setAutoCommit(originalAutoCommit); // restore auto-commits
            db.close();
        }
    }

    @Override
    public void copy(int fromCourseId, int toCourseId) throws SQLException {
        GradingScale source = findByCourse(fromCourseId); // grab the grading scale from the course to be copied
        if (source == null) {
            throw new SQLException("Course " + fromCourseId + " has no grading scale to copy.");
        }
        saveForCourse(toCourseId, source); // save this grading scale to the current course
    }
}