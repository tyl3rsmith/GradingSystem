package services.GradeStrategy;

import model.CompositeAssignment.Assignment;
import model.Course;

import java.util.List;
import java.util.Map;

public class GradeCalculator {

    /** Calculates grades for a course based on the courses weighting mode. */
    public Double calculate(Course course, List<Assignment> assignments, Map<Integer, Double> points) {
        GradeStrategy strategy;

        if (course.getWeightingMode().equals("ASSIGNMENT")) {
            strategy = new AssignmentWeightStrategy();
        } else {
            strategy = new TypeWeightStrategy();
        }

        return strategy.calculate(assignments, points);
    }
}
