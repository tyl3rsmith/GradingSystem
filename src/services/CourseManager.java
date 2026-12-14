package services;

import model.Course;
import model.Professor;

public interface CourseManager {
    public int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode);
    void deleteCourse(int id);
    public Course getCourseById(int id);
    Course openCourse(int courseId);
    void loadCourses(Professor professor);
}
