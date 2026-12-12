package model;

import java.util.Map;

public record StudentGrade(
        Student student,
        Map<Integer, Double> pointsByAssignment,
        Double percent,
        String letterGrade
) {
    public StudentGrade {
        pointsByAssignment = Map.copyOf(pointsByAssignment);
    }
}
