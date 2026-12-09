package model.CompositeAssignment;

import java.util.Map;

/**
 * COMPOSITE PATTERN: Component.
 *
 * The common interface for every kind of assignment.
 * A discrete assignment and a continual assignment (a group of smaller ones) behave the same way
 * getPercent() works the same for a continual and discrete assignments
 *
 * DiscreteAssignment (Leaf)      one assignment with its own weight and max points
 * ContinualAssignment (Composite) a group of assignments, each weighted differently
 */

public interface Assignment {
    int getId();
    String getName();

    /** Category this assignment belongs to (Homework, Project, Quiz, ...) */
    AssignmentType getType();

    /**
     * Relative weight among its siblings. In TYPE weighting mode this splits the
     * type's weight among the assignments of that type. Inside a continual
     * assignment it splits the parent's share among the children.
     * A value of 1 for everything means equal weighting.
     */
    double getWeightInType();

    /** Absolute weight (0..1) used in ASSIGNMENT weighting mode. Null in TYPE mode. */
    Double getWeight();

    boolean isDropped();
    void setDropped(boolean dropped);

    /**
     * Fraction earned by one student (1.0 = 100%, may exceed 1 for bonus points).
     *
     * Returns null when the assignment should be excluded from the calculation.
     * It is dropped, or the student has no score for it.
     * The grade calculator skips nulls and renormalizes over what remains.
     */
    Double getPercent(Map<Integer, Double> points);

    /** Lets the UI or DAO tell a group from a single assignment. */
    default boolean isComposite() { return false; }
}