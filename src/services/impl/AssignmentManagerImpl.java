package services.impl;

import database.AssignmentDAO;
import database.CourseDAO;
import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.AssignmentType;
import model.Course;
import services.AssignmentManager;

import java.sql.SQLException;
import java.util.List;

public class AssignmentManagerImpl implements AssignmentManager {

    private final AssignmentDAO assignmentDAO;
    private final CourseDAO courseDAO;

    public AssignmentManagerImpl(AssignmentDAO assignmentDAO, CourseDAO courseDAO) {
        this.assignmentDAO = assignmentDAO;
        this.courseDAO = courseDAO;
    }

    @Override
    public int createAssignment(int courseId, int typeId, String name, double maxPoints, double weightInType, Double weight) {
        requireName(name);
        requireMaxPoints(maxPoints);
        requireWeightInType(weightInType);
        requireValidSetup(courseId, typeId, weight);

        try {
            return assignmentDAO.createDiscrete(courseId, typeId, name.trim(), maxPoints, weightInType, weight);
        } catch (SQLException e) {
            throw translate("save the assignment", e);
        }
    }

    @Override
    public void deleteAssignmentType(int typeId) {
        try {
            assignmentDAO.deleteType(typeId);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY constraint failed")) {
                throw new IllegalArgumentException("This type still has assignments. Delete them first.", e);
            }
            throw translate("delete the assignment type", e);
        }
    }

    @Override
    public List<AssignmentType> getAssignmentTypes(int courseId) {
        try {
            return assignmentDAO.findTypesByCourse(courseId);
        } catch (SQLException exception) {
            throw translate("load assignment types", exception);
        }
    }

    @Override
    public int createContinualAssignment(int courseId, int typeId, String name, double weightInType, Double weight) {
        requireName(name);
        requireWeightInType(weightInType);
        requireValidSetup(courseId, typeId, weight);

        try {
            return assignmentDAO.createContinual(courseId, typeId, name.trim(), weightInType, weight);
        } catch (SQLException e) {
            throw translate("save the assignment", e);
        }
    }

    @Override
    public int addChildAssignment(int parentId, String name, double maxPoints, double weightInType) {
        requireName(name);
        requireMaxPoints(maxPoints);
        requireWeightInType(weightInType);

        Assignment parent = getAssignmentById(parentId);
        if (!parent.isComposite()) {
            throw new IllegalArgumentException("Only a continual assignment can have child assignments.");
        }

        try {
            // assignmentDAO copies course_id and type_id from the parent, so a child always shares its parent's type
            return assignmentDAO.createChild(parentId, name.trim(), maxPoints, weightInType);
        } catch (SQLException e) {
            throw translate("save the assignment", e);
        }
    }

    @Override
    public List<Assignment> getAssignments(int courseId) {
        try {
            return assignmentDAO.findByCourse(courseId);

        } catch (SQLException e) {
            throw translate("load the assignments", e);
        }
    }

    @Override
    public Assignment getAssignmentById(int id) {
        try {
            Assignment assignment = assignmentDAO.findById(id);
            if (assignment == null) {
                throw new IllegalArgumentException("No assignment found with id " + id);
            }
            return assignment;

        } catch (SQLException e) {
            throw translate("load the assignment", e);
        }
    }

    @Override
    public void updateMaxPoints(int id, double maxPoints) {
        requireMaxPoints(maxPoints);

        Assignment assignment = getAssignmentById(id);
        if (assignment.isComposite()) {
            throw new IllegalArgumentException("A continual assignment has no max points. Edit its child assignments instead.");
        }

        try {
            assignmentDAO.updateMaxPoints(id, maxPoints);
        } catch (SQLException e) {
            throw translate("update the max points", e);
        }
    }

    @Override
    public void setDropped(int id, boolean dropped) {
        getAssignmentById(id);
        try {
            assignmentDAO.setDropped(id, dropped);
        } catch (SQLException e) {
            throw translate("update the assignment", e);
        }
    }

    @Override
    public void deleteAssignment(int id) {
        getAssignmentById(id);
        try {
            assignmentDAO.delete(id);
        } catch (SQLException e) {
            throw translate("delete the assignment", e);
        }
    }

    @Override
    public int createAssignmentType(int courseId, String name, double weight) {
        requireName(name);

        if (weight < 0 || weight > 1) {
            throw new IllegalArgumentException("Type weight must be between 0 and 1.");
        }

        try {
            Course course = courseDAO.findById(courseId);

            if (course == null) {
                throw new IllegalArgumentException("No course found with id " + courseId);
            }

            return assignmentDAO.createType(courseId, name.trim(), weight);

        } catch (SQLException e) {
            throw translate("create the assignment type: " + name, e);
        }
    }

    /** Validation Helpers */
    private static void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Assignment name is required.");
        }
    }

    private static void requireMaxPoints(double maxPoints) {
        if (maxPoints <= 0) {
            throw new IllegalArgumentException("Max points must be greater than 0.");
        }
    }

    private static void requireWeightInType(double weightInType) {
        if (weightInType < 0) {
            throw new IllegalArgumentException("Weight can't be negative.");
        }
    }

    /** Checks the course exists, the type belongs to it, and weight matches the weighting mode. */
    private void requireValidSetup(int courseId, int typeId, Double weight) {
        try {
            Course course = courseDAO.findById(courseId);

            if (course == null) {
                throw new IllegalArgumentException("No course found with id " + courseId);
            }

            boolean typeBelongsToCourse = false;
            for (AssignmentType t : assignmentDAO.findTypesByCourse(courseId)) {
                if (t.getId() == typeId) {
                    typeBelongsToCourse = true;
                    break;
                }
            }

            if (!typeBelongsToCourse) {
                throw new IllegalArgumentException("That assignment type doesn't belong to this course.");
            }

            if ("TYPE".equals(course.getWeightingMode())) {
                if (weight != null) {
                    throw new IllegalArgumentException("This course weights by assignment type, so don't set a weight on the assignment.");
                }
            } else {
                if (weight == null) {
                    throw new IllegalArgumentException("A weight is required for this course.");
                }
                if (weight < 0 || weight > 1) {
                    throw new IllegalArgumentException("Weight must be between 0 and 1.");
                }
            }
        } catch (SQLException e) {
            throw translate("validate the assignment", e);
        }
    }

    /** Turns a SQLException into an exception the UI can show. */
    private static RuntimeException translate(String action, SQLException e) {
        if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
            return new IllegalArgumentException("An assignment with that name already exists in this course.", e);
        }
        return new IllegalStateException("Could not " + action + ": " + e.getMessage(), e);
    }
}