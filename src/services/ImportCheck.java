package services;

import database.DatabaseConnection;
import database.impl.AssignmentDAOImpl;
import database.impl.CourseDAOImpl;
import database.impl.GradingScaleDAOImpl;
import database.impl.ScoreDAOImpl;
import database.impl.StudentDAOImpl;
import model.Student;
import services.impl.CourseManagerImpl;
import services.impl.GradeManagerImpl;
import services.impl.RosterManagerImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ImportCheck {

    private static final String COURSE = "Test Course";
    private static final String SEMESTER = "Fall";
    private static final int YEAR = 2026;

    public static void main(String[] args) {
        String rosterPath = args.length > 0 ? args[0] : "src/data/roster.csv";
        String scoresPath = args.length > 1 ? args[1] : "src/data/scores.csv";

        try {
            int courseId = createTestCourse();
            System.out.println("Created \"" + COURSE + "\" (" + SEMESTER + " " + YEAR + "), id " + courseId
                    + ", with Homework 1-3 (Homework 40%) and Midterm (Exam 60%), each out of 100.\n");

            StudentDAOImpl studentDAO = new StudentDAOImpl();
            RosterManager rosterManager = new RosterManagerImpl(studentDAO);
            ScoreDAOImpl scoreDAO = new ScoreDAOImpl();
            CourseManager courseManager = new CourseManagerImpl(new CourseDAOImpl(), studentDAO,
                    new AssignmentDAOImpl(), new GradingScaleDAOImpl(), scoreDAO);
            GradeManager gradeManager = new GradeManagerImpl(scoreDAO, courseManager);

            ImportResult roster = rosterManager.importRoster(courseId, rosterPath);
            print("Roster import: " + rosterPath, roster);

            System.out.println("Roster now in the database:");
            for (Student s : rosterManager.getRoster(courseId)) {
                System.out.println("  " + s);
            }
            System.out.println();

            ImportResult scores = gradeManager.importScores(courseId, scoresPath);
            print("Score import: " + scoresPath, scores);

            System.out.println("Look at the data with:");
            System.out.println("  sqlite3 -header -box data/grading.db \"SELECT * FROM score;\"");
        } catch (Exception e) {
            System.out.println("\n[FAILED] " + e.getMessage());
            System.exit(1);
        } finally {
            DatabaseConnection.close();
        }
    }

    private static void print(String title, ImportResult result) {
        System.out.println(title);
        System.out.println("  Saved: " + result.getSaved()
                + "   Errors: " + result.getErrors().size()
                + "   Warnings: " + result.getWarnings().size());
        for (String error : result.getErrors()) {
            System.out.println("  [error]   " + error);
        }
        for (String warning : result.getWarnings()) {
            System.out.println("  [warning] " + warning);
        }
        System.out.println();
    }

    private static int createTestCourse() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM course WHERE name = ? AND semester = ? AND year = ?")) {
            ps.setString(1, COURSE);
            ps.setString(2, SEMESTER);
            ps.setInt(3, YEAR);
            ps.executeUpdate();
        }

        int courseId;
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO course (professor_id, name, semester, year, assignment_count) "
                        + "VALUES ((SELECT MIN(id) FROM professor), ?, ?, ?, 4)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, COURSE);
            ps.setString(2, SEMESTER);
            ps.setInt(3, YEAR);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                courseId = keys.getInt(1);
            }
        }

        int homework = addType(conn, courseId, "Homework", 0.4);
        int exam = addType(conn, courseId, "Exam", 0.6);
        addAssignment(conn, courseId, homework, "Homework 1");
        addAssignment(conn, courseId, homework, "Homework 2");
        addAssignment(conn, courseId, homework, "Homework 3");
        addAssignment(conn, courseId, exam, "Midterm");
        return courseId;
    }

    private static int addType(Connection conn, int courseId, String name, double weight) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO assignment_type (course_id, name, weight) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, courseId);
            ps.setString(2, name);
            ps.setDouble(3, weight);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void addAssignment(Connection conn, int courseId, int typeId, String name) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO assignment (course_id, type_id, name, max_points) VALUES (?, ?, ?, 100)")) {
            ps.setInt(1, courseId);
            ps.setInt(2, typeId);
            ps.setString(3, name);
            ps.executeUpdate();
        }
    }
}
