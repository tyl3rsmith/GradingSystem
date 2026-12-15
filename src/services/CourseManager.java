package services;

import model.Course;
import model.Professor;

public interface CourseManager {
    /** Creates a new course and returns its ID. */
    public int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode);

    /** Deletes a course by its ID. */
    void deleteCourse(int id);

    /** Returns a course by its ID. */
    public Course getCourseById(int id);

    /** Loads a course and its related data. */
    Course openCourse(int courseId);

    /** Loads all courses belonging to a professor. */
    void loadCourses(Professor professor);
}
