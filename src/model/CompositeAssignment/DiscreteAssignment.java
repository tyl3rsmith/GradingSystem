package model.CompositeAssignment;

import java.util.Map;

public class DiscreteAssignment extends AbstractAssignment {
    private double maxPoints;

    public DiscreteAssignment(int id, String name, AssignmentType type, double maxPoints, double weightInType, Double weight, boolean dropped) {
        super(id, name, type, weightInType, weight, dropped);
        setMaxPoints(maxPoints);
    }

    public double getMaxPoints() { return maxPoints; }

    public void setMaxPoints(double maxPoints) {
        if (maxPoints <= 0) {
            throw new IllegalArgumentException("Max points must be positive.");
        }
        this.maxPoints = maxPoints;
    }

    @Override
    public Double getPercent(Map<Integer, Double> points) {
        if (this.isDropped()) {
            return null;
        }

        Double earned = points.get(this.getId());
        return earned == null ? null : earned / maxPoints;
    }
}