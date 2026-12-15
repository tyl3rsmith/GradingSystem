package services;

import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.AssignmentType;
import model.Course;

import java.util.List;

public interface AssignmentManager {
    /** Creates an individual assignment. */
    int createAssignment(int courseId, int typeId, String name, double maxPoints, double weightInType, Double weight);

    /** Deletes an assignment type. */
    void deleteAssignmentType(int typeId);

    /** Creates a continual assignment group. */
    int createContinualAssignment(int courseId, int typeId, String name, double weightInType, Double weight);

    /** Adds a child assignment to a continual assignment. */
    int addChildAssignment(int parentId, String name, double maxPoints, double weightInType);

    /** Adds a child assignment with a specified weight. */
    int addChildAssignment(int parentId, String name, double maxPoints, double weightInType, Double weight);

    /** Adds a child continual assignment group. */
    int addChildContinualAssignment(int parentId, String name, double weightInType, Double weight);

    /** Copies assignments from one course to another. */
    void copyAssignmentsFrom(Course template, int targetCourseId);

    /** Returns all assignments for a course. */
    List<Assignment> getAssignments(int courseId);

    /** Returns all assignment types for a course. */
    List<AssignmentType> getAssignmentTypes(int courseId);

    /** Returns an assignment by its ID. */
    Assignment getAssignmentById(int id);

    /** Updates an assignment's maximum points. */
    void updateMaxPoints(int id, double maxPoints);

    /** Sets whether an assignment is dropped. */
    void setDropped(int id, boolean dropped);

    /** Deletes an assignment. */
    void deleteAssignment(int id);

    /** Creates an assignment type for a course. */
    int createAssignmentType(int courseId, String name, double weight);
}
