package services.impl;

import model.Course;
import model.Enrollment;
import model.StudentGrade;
import services.GradeStrategy.GradeCalculator;
import services.GradebookManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GradebookManagerImpl implements GradebookManager {
    private final GradeCalculator calculator = new GradeCalculator();

    @Override
    public List<StudentGrade> getGradebook(Course course) {
        List<StudentGrade> gradebook = new ArrayList<>();
        for (Enrollment enrollment : course.getEnrollments()) {
            Map<Integer, Double> points = enrollment.getScores();
            Double fraction = calculator.calculate(course, course.getAssignments(), points);
            Double percent = fraction == null ? null : fraction * 100.0;
            String letter = percent == null ? null : course.getGradingScale().letterFor(percent);

            gradebook.add(new StudentGrade(enrollment.getStudent(), points, percent, letter));
        }

        return gradebook;
    }
}