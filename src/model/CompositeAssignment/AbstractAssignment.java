package model.CompositeAssignment;

/**
 * Provides common fields and methods for assignments, including their
 * ID, name, type, weights, and dropped status.
 */

public abstract class AbstractAssignment implements Assignment {
    private final int id;
    private final String name;
    private final AssignmentType type;
    private final double weightInType;
    private final Double weight;
    private boolean dropped;

    protected AbstractAssignment(int id, String name, AssignmentType type, double weightInType, Double weight, boolean dropped) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.weightInType = weightInType;
        this.weight = weight;
        this.dropped = dropped;
    }

    @Override
    public int getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public AssignmentType getType() { return type; }

    @Override
    public double getWeightInType() { return weightInType; }

    @Override
    public Double getWeight() { return weight; }

    @Override
    public boolean isDropped() { return dropped; }

    @Override
    public void setDropped(boolean dropped) { this.dropped = dropped; }
}