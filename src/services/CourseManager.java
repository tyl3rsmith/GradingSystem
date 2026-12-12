package services;

import model.Course;
import model.Professor;

import java.util.List;

public interface CourseManager {
    public int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode);
    void deleteCourse(int id);
    public Course getCourseById(int id);
    public List<Course> getAllCourses(String semester, int year);
    List<Course> getAllCourses();
}
