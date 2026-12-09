package services.GradeStrategy;

import model.CompositeAssignment.Assignment;

import java.util.List;
import java.util.Map;

public class AssignmentWeightStrategy implements GradeStrategy {

    /** Calculate grades for a student by taking a weighted sum of each assignment.
     *
     * @param assignments List of all assignments we're calculating grades from.
     * @param points Key: Assignment ID, Value: Points the student earned.
     * @return Double: Calculated grade
     */
    @Override
    public Double calculate(List<Assignment> assignments, Map<Integer, Double> points) {
        double weightedSum = 0.0;
        double weightTotal = 0.0;

        for (Assignment assignment : assignments) {

            // Works for both DiscreteAssignment and ContinualAssignment
            Double percent = assignment.getPercent(points);
            if (percent == null) {
                continue;
            }

            // In ASSIGNMENT mode, each top-level assignment has its own absolute weight
            double weight = assignment.getWeight();

            weightedSum += percent * weight;
            weightTotal += weight;
        }

        return weightTotal == 0 ? null : weightedSum / weightTotal;
    }
}
