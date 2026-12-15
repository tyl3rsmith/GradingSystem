package database;

import model.Course;
import model.Professor;

import java.sql.SQLException;
import java.util.List;

public interface CourseDAO {
    /** Creates a course and returns its ID. */
    int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode) throws SQLException;

    /** Deletes a course by its ID. */
    boolean deleteCourse(int id) throws SQLException;

    /** Returns all courses belonging to a professor. */
    List<Course> getCourses(int professorId) throws SQLException;

    /** Finds a course by its ID. */
    Course findById(int id) throws SQLException;

    /** Reactivates a student's enrollment in a course. */
    void activateEnrollment(int courseId, String studentId) throws SQLException;

    /** Deactivates a student's enrollment in a course. */
    void deactivateEnrollment(int courseId, String studentId) throws SQLException;
}
