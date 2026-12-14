package services;

import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.AssignmentType;
import model.Course;

import java.util.List;

public interface AssignmentManager {
    int createAssignment(
            int courseId,
            int typeId,
            String name,
            double maxPoints,
            double weightInType,
            Double weight
    );
    
    void deleteAssignmentType(int typeId);

    int createContinualAssignment(
            int courseId,
            int typeId,
            String name,
            double weightInType,
            Double weight
    );

    int addChildAssignment(
            int parentId,
            String name,
            double maxPoints,
            double weightInType
    );

    int addChildAssignment(
            int parentId,
            String name,
            double maxPoints,
            double weightInType,
            Double weight
    );

    int addChildContinualAssignment(
            int parentId,
            String name,
            double weightInType,
            Double weight
    );

    void copyAssignmentsFrom(Course template, int targetCourseId);

    List<Assignment> getAssignments(int courseId);

    List<AssignmentType> getAssignmentTypes(int courseId);

    Assignment getAssignmentById(int id);

    void updateMaxPoints(int id, double maxPoints);

    void setDropped(int id, boolean dropped);

    void deleteAssignment(int id);

    int createAssignmentType(int courseId, String name, double weight);
}
