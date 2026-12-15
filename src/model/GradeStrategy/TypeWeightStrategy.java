package model.GradeStrategy;

import model.CompositeAssignment.Assignment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates a course grade by first calculating a weighted average
 * within each assignment type, then combining the type averages using
 * their assigned weights. Types without graded assignments are skipped.
 */

public class TypeWeightStrategy implements GradeStrategy {

    @Override
    public Double calculate(List<Assignment> assignments, Map<Integer, Double> points) {

        // Group assignments by type.
        // Key: Assignment type ID.
        // Value: All assignments belonging to that type.
        Map<Integer, List<Assignment>> assignmentsByType = new HashMap<>();
        for (Assignment assignment : assignments) {

            int typeId = assignment.getType().getId();

            if (!assignmentsByType.containsKey(typeId)) {
                assignmentsByType.put(typeId, new ArrayList<>());
            }
            assignmentsByType.get(typeId).add(assignment);
        }

        double finalGrade = 0;
        double totalTypeWeight = 0;

        for (List<Assignment> typeAssignments : assignmentsByType.values()) {
            double weightedSum = 0;
            double weightTotal = 0;

            for (Assignment assignment : typeAssignments) {
                Double percent = assignment.getPercent(points);

                if (percent == null) continue;

                double weight = assignment.getWeightInType();

                weightedSum += percent * weight;
                weightTotal += weight;
            }

            // Skip types with no graded assignments
            if (weightTotal == 0) {
                continue;
            }

            double typePercent = weightedSum / weightTotal;
            double typeWeight = typeAssignments.get(0).getType().getWeight();

            finalGrade += typePercent * typeWeight;
            totalTypeWeight += typeWeight;

        }

        // Renormalize if some types have no graded assignments
        return totalTypeWeight == 0 ? null : finalGrade / totalTypeWeight;
    }
}
