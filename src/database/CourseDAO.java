package database;

import model.Course;

import java.util.List;

public interface CourseDAO {
    public void createCourse(Course course);
    public List<Course> getCourses();
}
