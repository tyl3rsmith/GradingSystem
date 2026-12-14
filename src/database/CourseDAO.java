package database;

import model.Course;
import model.Professor;

import java.sql.SQLException;
import java.util.List;

public interface CourseDAO {
    int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode) throws SQLException;
    boolean deleteCourse(int id) throws SQLException;
    List<Course> getCourses(int professorId) throws SQLException;
    Course findById(int id) throws SQLException;
    void activateEnrollment(int courseId, String studentId) throws SQLException;
    void deactivateEnrollment(int courseId, String studentId) throws SQLException;

}
