package model.CompositeAssignment;

import java.util.Map;

public interface Assignment {
    int getId();

    String getName();

    AssignmentType getType();

    double getWeightInType();

    Double getWeight();

    boolean isDropped();

    void setDropped(boolean dropped);

    Double getPercent(Map<Integer, Double> points);

    default boolean isComposite() { return false; }
}