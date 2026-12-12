package services.impl;

import database.AssignmentDAO;
import database.CourseDAO;
import database.GradingScaleDAO;
import database.ScoreDAO;
import database.StudentDAO;
import database.ScoreDAO.ScoreEntry;
import model.CompositeAssignment.Assignment;
import model.Course;
import model.GradingScale;
import model.Student;
import model.StudentGrade;
import services.GradeStrategy.GradeCalculator;
import services.GradebookManager;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GradebookManagerImpl implements GradebookManager {
    private final CourseDAO courseDAO;
    private final StudentDAO studentDAO;
    private final AssignmentDAO assignmentDAO;
    private final ScoreDAO scoreDAO;
    private final GradingScaleDAO gradingScaleDAO;
    private final GradeCalculator calculator = new GradeCalculator();

    public GradebookManagerImpl(
            CourseDAO courseDAO,
            StudentDAO studentDAO,
            AssignmentDAO assignmentDAO,
            ScoreDAO scoreDAO,
            GradingScaleDAO gradingScaleDAO
    ) {
        this.courseDAO = Objects.requireNonNull(courseDAO);
        this.studentDAO = Objects.requireNonNull(studentDAO);
        this.assignmentDAO = Objects.requireNonNull(assignmentDAO);
        this.scoreDAO = Objects.requireNonNull(scoreDAO);
        this.gradingScaleDAO = Objects.requireNonNull(gradingScaleDAO);
    }

    @Override
    public List<StudentGrade> getGradebook(int courseId) {
        try {
            Course course = courseDAO.findById(courseId);
            if (course == null) {
                throw new IllegalArgumentException(
                        "No course found with id " + courseId
                );
            }

            List<Student> students = studentDAO.getRoster(courseId);
            List<Assignment> assignments =
                    assignmentDAO.findByCourse(courseId);
            List<ScoreEntry> scoreEntries = scoreDAO.getScores(courseId);

            Map<String, Map<Integer, Double>> pointsByStudent =
                    new HashMap<>();
            for (ScoreEntry entry : scoreEntries) {
                if (entry.points() == null) {
                    continue;
                }

                pointsByStudent
                        .computeIfAbsent(entry.studentId(), ignored -> new HashMap<>())
                        .put(entry.assignmentId(), entry.points());
            }

            GradingScale gradingScale =
                    gradingScaleDAO.findByCourse(courseId);
            if (gradingScale == null) {
                gradingScale = new GradingScale();
            }

            List<StudentGrade> gradebook = new ArrayList<>();
            for (Student student : students) {
                Map<Integer, Double> points = pointsByStudent.getOrDefault(
                        student.getStudentId(),
                        Map.of()
                );

                Double fraction =
                        calculator.calculate(course, assignments, points);
                Double percent = fraction == null ? null : fraction * 100.0;
                String letter = percent == null
                        ? null
                        : gradingScale.letterFor(percent);

                gradebook.add(new StudentGrade(
                        student,
                        points,
                        percent,
                        letter
                ));
            }

            return gradebook;
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not load gradebook: " + exception.getMessage(),
                    exception
            );
        }
    }
}
