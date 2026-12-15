package model.CompositeAssignment;

/**
 * Represents an assignment category, storing its name and the
 * weight it contributes to the overall course grade.
 */

public class AssignmentType {
    private final int id;
    private final String name; // homework, project, quiz
    private final double weight; // decimal between 0 and 1

    public AssignmentType(int id, String name, double weight) {
        this.id = id;
        this.name = name;
        this.weight = weight;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getWeight() { return weight; }
}