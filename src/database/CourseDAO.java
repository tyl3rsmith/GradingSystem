package database;

import model.Course;
import model.Professor;

import java.sql.SQLException;
import java.util.List;

public interface CourseDAO {
    int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode) throws SQLException;
    boolean deleteCourse(int id) throws SQLException;
    List<Course> getCourses() throws SQLException;
    Course findById(int id) throws SQLException;
    List<Course> getCourses(String semester, int year) throws SQLException;
}
