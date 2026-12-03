package services.impl;

import database.CourseDAO;
import model.Course;
import services.CourseManager;

import java.util.List;

public class CourseManagerImpl implements CourseManager {

    private CourseDAO courseDAO;

    public CourseManagerImpl(CourseDAO courseDAO) {
        this.courseDAO = courseDAO;
    }

    @Override
    public int createCourse(String name, String semester, int year) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Class name is required.");
        }

        if (semester == null || semester.isBlank()) {
            throw new IllegalArgumentException("Semester is required.");
        }

        Course course = new Course(name, semester, year);

        // return database id of created course
        // return courseDAO.createCourse(course);
        return -1;
    }

    @Override
    public Course getCourseById(int id) {
        return null;
    }

    @Override
    public List<Course> getAllCourses(String semester, int year) {
        return List.of();
    }

    @Override
    public List<Course> getAllCourses() {
        return List.of();
    }
}