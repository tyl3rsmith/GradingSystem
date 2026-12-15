package model;

import java.util.Map;

/**
 * Stores a student's calculated grade information for a course,
 * including assignment scores, overall percentage, letter grade,
 * and enrollment status.
 */

public record StudentGrade(
        Student student,
        Map<Integer, Double> pointsByAssignment,
        Double percent,
        String letterGrade,
        boolean active
) {
    public StudentGrade {
        pointsByAssignment = Map.copyOf(pointsByAssignment);
    }


}
