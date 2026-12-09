package services.GradeStrategy;

import model.CompositeAssignment.Assignment;

import java.util.List;
import java.util.Map;

public interface GradeStrategy {

    /** Calculate Grades
     *
     * @param assignments List of all assignments we're calculating grades from.
     * @param points Key: Assignment ID, Value: Points the student earned.
     * @return Calculated grade.
     */
    Double calculate(List<Assignment> assignments, Map<Integer, Double> points);
}
