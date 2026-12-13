package model.CompositeAssignment;

import java.util.Map;

/**
 * COMPOSITE PATTERN: Leaf.
 *
 * A single assignment ("Homework 1", "Quiz 5", "Final Exam", ...).
 * It has no children and is the only kind of assignment that holds max points and receives uploaded
 * scores, so it is where the percentage is actually computed.
 *
 * In the database this is an assignment row where max_points IS NOT NULL.
 */

public class DiscreteAssignment extends AbstractAssignment {
    private double maxPoints;

    public DiscreteAssignment(int id, String name, AssignmentType type, double maxPoints, double weightInType, Double weight, boolean dropped) {
        super(id, name, type, weightInType, weight, dropped);
        setMaxPoints(maxPoints);
    }

    public double getMaxPoints() { return maxPoints; }

    /** The professor may edit max points, but it must always stay positive */
    public void setMaxPoints(double maxPoints) {
        if (maxPoints <= 0) {
            throw new IllegalArgumentException("Max points must be positive.");
        }
        this.maxPoints = maxPoints;
    }

    /**
     * Base case of the recursion: compute the fraction directly from the score.
     * Not dividing by a capped value is what allows results above 1.0 (bonus points).
     * An ungraded assignment counts as zero; a dropped assignment is excluded.
     */
    @Override
    public Double getPercent(Map<Integer, Double> points) {
        if (this.isDropped()) { // dropped: excluded from the calculation
            return null;
        }

        Double earned = points.get(this.getId());
        return earned == null ? 0.0 : earned / maxPoints;
    }
}
