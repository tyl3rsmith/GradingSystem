package database.impl;

import database.AssignmentDAO;
import database.DatabaseConnection;
import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.AssignmentType;
import model.CompositeAssignment.ContinualAssignment;
import model.CompositeAssignment.DiscreteAssignment;

import javax.xml.crypto.Data;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implements AssignmentDAO to manage assignments and assignment types
 * in the database. Handles creating, updating, deleting, and retrieving
 * assignments, including nested continual assignment groups. It also
 * rebuilds the assignment hierarchy and maps database records to
 * the appropriate assignment objects.
 */

public class AssignmentDAOImpl implements AssignmentDAO {

    @Override
    public List<Assignment> findByCourse(int courseId) throws SQLException {
        String sql = "SELECT a.id, a.parent_id, a.name, a.max_points, "
                + "a.weight_in_type, a.weight, a.dropped, "
                + "t.id AS type_id, t.name AS type_name, t.weight AS type_weight "
                + "FROM assignment a "
                + "JOIN assignment_type t ON a.type_id = t.id "
                + "WHERE a.course_id = ? "
                + "ORDER BY a.id";

        Map<Integer, Assignment> assignments = new LinkedHashMap<>();
        List<Assignment> roots = new ArrayList<>();

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Assignment assignment = mapRow(rs);
                    assignments.put(assignment.getId(), assignment);
                }
            }
        }

        // attach each assignment to its parent, if it has one
        for (Assignment assignment : assignments.values()) {
            int parentId = getParentId(courseId, assignment.getId());

            if (parentId == 0) {
                roots.add(assignment);
            } else {
                Assignment parent = assignments.get(parentId);

                if (!(parent instanceof ContinualAssignment)) {
                    throw new SQLException("Parent assignment " + parentId + " is not composite.");
                }

                ((ContinualAssignment) parent).add(assignment);
            }
        }

        return roots;
    }

    @Override
    public Assignment findById(int id) throws SQLException {
        // Find the course containing the assignment
        String sql = "SELECT course_id FROM assignment WHERE id = ?";
        int courseId;

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) { // check whether the assignment exists
                    return null;
                }

                courseId = rs.getInt("course_id"); // if it exists retrieve its course_id
            }
        }

        // load the courses assignments and search through the assignment hierarchy
        for (Assignment assignment : findByCourse(courseId)) {

            // recursively search for the assignment with the requested ID
            Assignment found = findInTree(assignment, id);

            if (found != null) {
                return found;
            }
        }

        return null; // return null if nothing is found
    }

    @Override
    public List<AssignmentType> findTypesByCourse(int courseId) throws SQLException {
        String sql = "SELECT id, name, weight FROM assignment_type "
                + "WHERE course_id = ?";

        List<AssignmentType> types = new ArrayList<>();

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    types.add(new AssignmentType(rs.getInt("id"), rs.getString("name"), rs.getDouble("weight")));
                }
            }
        }

        return types;
    }

    @Override
    public int createDiscrete(int courseId, int typeId, String name, double maxPoints, double weightInType, Double weight) throws SQLException {
        // Discrete assignments have max_points set
        String sql = "INSERT INTO assignment "
                + "(course_id, type_id, name, max_points, weight_in_type, weight) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        return insertAssignment(sql, courseId, typeId, name, maxPoints, weightInType, weight);
    }

    @Override
    public int createContinual(int courseId, int typeId, String name, double weightInType, Double weight) throws SQLException {
        // Continual assignments have max_points = NULL
        String sql = "INSERT INTO assignment "
                + "(course_id, type_id, name, max_points, weight_in_type, weight) "
                + "VALUES (?, ?, ?, NULL, ?, ?)";

        return insertAssignment(sql, courseId, typeId, name, null, weightInType, weight);
    }

    @Override
    public int createChild(int parentId, String name, double maxPoints, double weightInType) throws SQLException {
        return createChild(parentId, name, maxPoints, weightInType, null);
    }

    @Override
    public int createChild(
            int parentId,
            String name,
            double maxPoints,
            double weightInType,
            Double weight
    ) throws SQLException {
        /**
         * 1. Find the parent assignment using WHERE id = ?.
         * 2. Check that max_points IS NULL, meaning the parent is a continual assignment.
         * 3. Copy the parent's course_id and type_id.
         * 4. Use the parent's id as the child's parent_id.
         * 5. Insert the child's name, max points, and weight.
         */

        String sql = "INSERT INTO assignment "
                + "(course_id, type_id, parent_id, name, max_points, weight_in_type, weight) "
                + "SELECT course_id, type_id, id, ?, ?, ?, ? "
                + "FROM assignment WHERE id = ? AND max_points IS NULL";

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, name);
            pstmt.setDouble(2, maxPoints);
            pstmt.setDouble(3, weightInType);
            setNullableWeight(pstmt, 4, weight);
            pstmt.setInt(5, parentId);

            int rows = pstmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Parent assignment does not exist or is not composite.");
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Assignment was inserted but no id was returned.");
    }

    @Override
    public int createChildContinual(
            int parentId,
            String name,
            double weightInType,
            Double weight
    ) throws SQLException {
        String sql = "INSERT INTO assignment "
                + "(course_id, type_id, parent_id, name, max_points, weight_in_type, weight) "
                + "SELECT course_id, type_id, id, ?, NULL, ?, ? "
                + "FROM assignment WHERE id = ? AND max_points IS NULL";

        try (Connection db = DatabaseConnection.getConnection();
             PreparedStatement pstmt = db.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {
            pstmt.setString(1, name);
            pstmt.setDouble(2, weightInType);
            setNullableWeight(pstmt, 3, weight);
            pstmt.setInt(4, parentId);

            int rows = pstmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException(
                        "Parent assignment does not exist or is not composite."
                );
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Assignment was inserted but no id was returned.");
    }

    @Override
    public void updateMaxPoints(int id, double maxPoints) throws SQLException {
        String sql = "UPDATE assignment SET max_points = ? "
                + "WHERE id = ? AND max_points IS NOT NULL";

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setDouble(1, maxPoints);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void setDropped(int id, boolean dropped) throws SQLException {
        String sql = "UPDATE assignment SET dropped = ? WHERE id = ?";

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, dropped ? 1 : 0);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM assignment WHERE id = ?";

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }

    }

    @Override
    public int createType(int courseId, String name, double weight) throws SQLException {
        String sql = "INSERT INTO assignment_type (course_id, name, weight)" +
                     "VALUES (?, ?, ?)";

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, courseId);
            pstmt.setString(2, name);
            pstmt.setDouble(3, weight);

            int rows = pstmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Error creating assignment type: " + name);
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Assignment type was inserted but no ID was returned.");
    }

    @Override
    public void deleteType(int typeId) throws SQLException {
        String sql = "DELETE FROM assignment_type WHERE id = ?";
        Connection db = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, typeId);
            pstmt.executeUpdate();
        }
    }

    /** Helper method for inserting an assignment into the database. */
    private int insertAssignment(String sql, int courseId, int typeId, String name, Double maxPoints, double weightInType, Double weight) throws SQLException {

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, courseId);
            pstmt.setInt(2, typeId);
            pstmt.setString(3, name);

            if (maxPoints == null) { // continual assignment
                pstmt.setDouble(4, weightInType);
                setNullableWeight(pstmt, 5, weight);
            } else { // discrete assignment
                pstmt.setDouble(4, maxPoints);
                pstmt.setDouble(5, weightInType);
                setNullableWeight(pstmt, 6, weight);
            }

            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Assignment was inserted but no id was returned.");
    }

    /** Handles inserting a Double value into the database when that value might be null
     * TYPE: The assignment's absolute weight is unused, so weight is null.
     * ASSIGNMENT: Each assignment has its own absolute weight, so weight contains a value between 0 and 1.
     */
    private void setNullableWeight(PreparedStatement pstmt, int index, Double weight) throws SQLException {
        if (weight == null) {
            pstmt.setNull(index, Types.REAL);
        } else {
            pstmt.setDouble(index, weight);
        }
    }

    /** Converts one row from the SQL query into an Assignment Object */
    private Assignment mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");

        AssignmentType type = new AssignmentType(rs.getInt("type_id"), rs.getString("type_name"), rs.getDouble("type_weight"));

        double maxPoints = rs.getDouble("max_points");
        boolean isContinual = rs.wasNull();

        double weight = rs.getDouble("weight");
        Double assignmentWeight = rs.wasNull() ? null : weight;

        boolean dropped = rs.getInt("dropped") == 1;
        double weightInType = rs.getDouble("weight_in_type");

        if (isContinual) {
            return new ContinualAssignment(id, name, type, weightInType, assignmentWeight, dropped);
        } else {
            return new DiscreteAssignment(id, name, type, maxPoints, weightInType, assignmentWeight, dropped);
        }
    }

    /** Helper to get the id of the parent assignment. */
    private int getParentId(int courseId, int assignmentId) throws SQLException {
        String sql = "SELECT parent_id FROM assignment "
                + "WHERE id = ? AND course_id = ?";

        try (Connection db = DatabaseConnection.getConnection(); PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setInt(1, assignmentId);
            pstmt.setInt(2, courseId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int parentId = rs.getInt("parent_id");
                    return rs.wasNull() ? 0 : parentId;
                }
            }
        }

        return 0;
    }

    /** Recursively search assignment hierarchy for an assignment. */
    private Assignment findInTree(Assignment assignment, int id) {
        // base case: leaf assignment
        if (assignment.getId() == id) {
            return assignment;
        }

        // recursive case: continual assignment
        if (assignment instanceof ContinualAssignment) {
            for (Assignment child : ((ContinualAssignment) assignment).getChildren()) {
                Assignment found = findInTree(child, id); // recurse on child nodes

                if (found != null) {
                    return found;
                }
            }
        }
        // assignment doesn't exist
        return null;
    }
}
