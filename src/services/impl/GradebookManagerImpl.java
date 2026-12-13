package services.impl;

import database.ScoreDAO;
import database.ScoreDAO.ScoreEntry;
import model.Course;
import model.Student;
import model.StudentGrade;
import services.CourseManager;
import services.GradeStrategy.GradeCalculator;
import services.GradebookManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GradebookManagerImpl implements GradebookManager {
    private final CourseManager courseManager;
    private final ScoreDAO scoreDAO;
    private final GradeCalculator calculator = new GradeCalculator();

    public GradebookManagerImpl(CourseManager courseManager, ScoreDAO scoreDAO) {
        this.courseManager = Objects.requireNonNull(courseManager);
        this.scoreDAO = Objects.requireNonNull(scoreDAO);
    }

    @Override
    public List<StudentGrade> getGradebook(int courseId) {
        Course course = courseManager.openCourse(courseId);

        Map<String, Map<Integer, Double>> pointsByStudent = new HashMap<>();
        for (ScoreEntry entry : scoreDAO.getScores(courseId)) {
            if (entry.points() == null) {
                continue;
            }
            pointsByStudent
                    .computeIfAbsent(entry.studentId(), ignored -> new HashMap<>())
                    .put(entry.assignmentId(), entry.points());
        }

        List<StudentGrade> gradebook = new ArrayList<>();
        for (Student student : course.getStudents()) {
            Map<Integer, Double> points = pointsByStudent.getOrDefault(student.getStudentId(), Map.of());

            Double fraction = calculator.calculate(course, course.getAssignments(), points);
            Double percent = fraction == null ? null : fraction * 100.0;
            String letter = percent == null ? null : course.getGradingScale().letterFor(percent);

            gradebook.add(new StudentGrade(student, points, percent, letter));
        }

        return gradebook;
    }
}