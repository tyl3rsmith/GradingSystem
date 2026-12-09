package model.CompositeAssignment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ContinualAssignment extends AbstractAssignment {
    private final List<Assignment> children = new ArrayList<>();

    public ContinualAssignment(int id, String name, AssignmentType type, double weightInType, Double weight, boolean dropped) {
        super(id, name, type, weightInType, weight, dropped);
    }

    public void add(Assignment child) { children.add(child); }

    public List<Assignment> getChildren() { return List.copyOf(children); }

    @Override
    public boolean isComposite() { return true; }

    @Override
    public Double getPercent(Map<Integer, Double> points) {
        if (this.isDropped()) return null;

        double weightedSum = 0;
        double weightTotal = 0;

        for (Assignment child : children) {
            Double pct = child.getPercent(points);
            if (pct == null) continue;
            weightedSum += pct * child.getWeightInType();
            weightTotal += child.getWeightInType();
        }

        return weightTotal == 0 ? null : weightedSum / weightTotal;
    }
}