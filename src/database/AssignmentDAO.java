package database;

import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.AssignmentType;

import java.sql.SQLException;
import java.util.List;

public interface AssignmentDAO {

    /** Finds any top-level assignments for a course, with continual assignments' subparts attached. */
    List<Assignment> findByCourse(int courseId) throws SQLException;

    /** Finds any assignment given its id (top-level or child), or null if not found. */
    Assignment findById(int id) throws SQLException;

    /** Finds all assignment types defined for the specified course. */
    List<AssignmentType> findTypesByCourse(int courseId) throws SQLException;

    /** Inserts a discrete assignment (max_points set). Returns the new id. */
    int createDiscrete(int courseId, int typeId, String name, double maxPoints, double weightInType, Double weight) throws SQLException;

    /** Inserts a continual assignment (max_points NULL). Returns the new id. */
    int createContinual(int courseId, int typeId, String name, double weightInType, Double weight) throws SQLException;

    /**
     * Inserts a discrete assignment under a continual assignment.
     * Should copy course_id and type_id from the parent.
     * Returns the id of the child.
     */
    int createChild(int parentId, String name, double maxPoints, double weightInType) throws SQLException;

    /** Inserts a discrete child while preserving an optional assignment weight. */
    int createChild(int parentId, String name, double maxPoints, double weightInType, Double weight) throws SQLException;

    /** Inserts a continual child under another continual assignment. */
    int createChildContinual(int parentId, String name, double weightInType, Double weight) throws SQLException;

    /** Edit the maximum points for an assignment */
    void updateMaxPoints(int id, double maxPoints) throws SQLException;

    /** Drop an assignment. */
    void setDropped(int id, boolean dropped) throws SQLException;

    /** Delete an assignment. */
    void delete(int id) throws SQLException;

    /** Define an assignment type. */
    int createType(int courseId, String name, double weight) throws SQLException;

    /** Delete an assignment type. */
    void deleteType(int typeId) throws SQLException;
}
