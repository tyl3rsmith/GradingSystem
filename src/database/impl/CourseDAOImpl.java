package database.impl;

import database.CourseDAO;
import database.DatabaseConnection;
import model.Course;
import model.Professor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CourseDAOImpl implements CourseDAO {

    @Override
    public int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode) throws SQLException {
        String sql = "INSERT INTO course(professor_id, name, semester, year, assignment_count, weighting_mode) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection db = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, professor.getId());
            pstmt.setString(2, name);
            pstmt.setString(3, semester);
            pstmt.setInt(4, year);
            pstmt.setInt(5, assignmentCount);
            pstmt.setString(6, weightingMode);
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new SQLException("Course was inserted but no id was returned");
        }
    }

    @Override
    public boolean deleteCourse(int id) throws SQLException {
        String sql = "DELETE FROM course WHERE id = ?";

        Connection db = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public Course findById(int id) throws SQLException {
        String sql = "SELECT id, name, semester, year, assignment_count, weighting_mode "
                + "FROM course WHERE id = ?";

        Connection db = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Course> getCourses() throws SQLException {
        String sql = "SELECT id, name, semester, year, assignment_count, weighting_mode FROM course";
        List<Course> courses = new ArrayList<>();

        Connection db = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = db.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                courses.add(mapRow(rs));
            }
        }
        return courses;
    }

    @Override
    public List<Course> getCourses(String semester, int year) throws SQLException {
        String sql = "SELECT id, name, semester, year, assignment_count, weighting_mode "
                + "FROM course WHERE semester = ? AND year = ?";
        List<Course> courses = new ArrayList<>();

        Connection db = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setString(1, semester);
            pstmt.setInt(2, year);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(mapRow(rs));
                }
            }
        }
        return courses;
    }

    private static Course mapRow(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("semester"),
                rs.getInt("year"),
                rs.getInt("assignment_count"),
                rs.getString("weighting_mode"));
    }
}
