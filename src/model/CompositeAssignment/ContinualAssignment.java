package model.CompositeAssignment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * COMPOSITE PATTERN: Composite.
 *
 * A group of smaller assignments that count together, such as "Weekly Quizzes"
 * made of Week 1..Week N, each weighted differently. It holds children typed as
 * the Assignment interface, so a child can be a DiscreteAssignment or another
 * ContinualAssignment (nested groups).
 *
 * It has no max points and no scores of its own. Its result is derived from its
 * children. In the database this is an assignment row where max_points IS NULL,
 * and its children are the rows whose parent_id points at it.
 */

public class ContinualAssignment extends AbstractAssignment {
    private final List<Assignment> children = new ArrayList<>();

    public ContinualAssignment(int id, String name, AssignmentType type, double weightInType, Double weight, boolean dropped) {
        super(id, name, type, weightInType, weight, dropped);
    }

    public void add(Assignment child) { children.add(child); }

    public List<Assignment> getChildren() { return List.copyOf(children); }

    @Override
    public boolean isComposite() { return true; }

    /**
     * Recursive case: the weighted average of the children's fractions.
     *
     * Delegates to child.getPercent() to calculate the percentage.
     *
     * Dropped children return null and are skipped; ungraded children count as
     * zero. The remaining active child weights are renormalized by weightTotal.
     */
    @Override
    public Double getPercent(Map<Integer, Double> points) {
        if (this.isDropped()) return null; // dropping the whole group excludes every child

        double weightedSum = 0;
        double weightTotal = 0;

        for (Assignment child : children) {
            Double pct = child.getPercent(points); // uniform call on leaf or composite
            if (pct == null) continue;
            weightedSum += pct * child.getWeightInType();
            weightTotal += child.getWeightInType();
        }

        // If every child was skipped there is nothing to average, so exclude the group
        return weightTotal == 0 ? null : weightedSum / weightTotal;
    }
}
