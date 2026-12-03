package services;

import model.Course;

import java.util.List;

public interface CourseManager {
    public int createCourse(String name, String semester, int year);
    public Course getCourseById(int id);
    public List<Course> getAllCourses(String semester, int year);
    List<Course> getAllCourses();
}
