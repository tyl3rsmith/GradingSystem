package services.impl;

import model.Course;
import model.Enrollment;
import model.StudentGrade;
import services.GradebookManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Calculates student percentages and letter grades to generate
 * the gradebook for a course.
 */

public class GradebookManagerImpl implements GradebookManager {

    @Override
    public List<StudentGrade> getGradebook(Course course) {
        List<StudentGrade> gradebook = new ArrayList<>();

        for (Enrollment enrollment : course.getEnrollments()) {
            Map<Integer, Double> points = enrollment.getScores();

            Double fraction = course.calculateGrade(points);
            Double percent = fraction == null ? null : fraction * 100.0;
            String letter = percent == null
                    ? null
                    : course.getGradingScale().letterFor(percent);

            gradebook.add(new StudentGrade(
                    enrollment.getStudent(),
                    points,
                    percent,
                    letter,
                    enrollment.isActive()
            ));
        }

        return gradebook;
    }
}