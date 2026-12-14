package services.impl;

import database.CourseDAO;
import model.Course;
import model.Professor;
import services.CourseManager;
import database.AssignmentDAO;
import database.GradingScaleDAO;
import database.StudentDAO;
import database.ScoreDAO;
import database.ScoreDAO.ScoreEntry;
import model.Enrollment;
import model.Student;
import model.GradingScale;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CourseManagerImpl implements CourseManager {

    private final CourseDAO courseDAO;
    private final StudentDAO studentDAO;
    private final AssignmentDAO assignmentDAO;
    private final GradingScaleDAO gradingScaleDAO;
    private final ScoreDAO scoreDAO;

    public CourseManagerImpl(CourseDAO courseDAO, StudentDAO studentDAO, AssignmentDAO assignmentDAO, GradingScaleDAO gradingScaleDAO, ScoreDAO scoreDAO) {
        this.courseDAO = courseDAO;
        this.studentDAO = studentDAO;
        this.assignmentDAO = assignmentDAO;
        this.gradingScaleDAO = gradingScaleDAO;
        this.scoreDAO = scoreDAO;
    }

    @Override
    public int createCourse(Professor professor, String name, String semester, int year, int assignmentCount, String weightingMode) {
        if (professor == null) {
            throw new IllegalArgumentException("A professor is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Class name is required.");
        }
        if (semester == null || semester.isBlank()) {
            throw new IllegalArgumentException("Semester is required.");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Invalid year.");
        }
        if (assignmentCount < 0) {
            throw new IllegalArgumentException("Assignment count can't be negative.");
        }
        if (!"TYPE".equals(weightingMode) && !"ASSIGNMENT".equals(weightingMode)) {
            throw new IllegalArgumentException("Weighting mode must be TYPE or ASSIGNMENT.");
        }

        try {
            return courseDAO.createCourse(professor, name.trim(), semester.trim(), year,
                    assignmentCount, weightingMode);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                throw new IllegalArgumentException("That course already exists for this semester.", e);
            }
            throw new IllegalStateException("Could not save the course: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteCourse(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("A valid course is required.");
        }

        try {
            if (!courseDAO.deleteCourse(id)) {
                throw new IllegalArgumentException(
                        "The class no longer exists. Refresh the class list and try again."
                );
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not delete the class: " + e.getMessage(), e
            );
        }
    }

    @Override
    public Course getCourseById(int id) {
        try {
            Course course = courseDAO.findById(id);
            if (course == null) {
                throw new IllegalArgumentException("No course found with id " + id);
            }
            return course;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load the course: " + e.getMessage(), e);
        }
    }

    @Override
    public Course openCourse(int courseId) {
        Course course = getCourseById(courseId);
        try {
            List<Student> students = studentDAO.getRoster(courseId);
            course.setEnrollments(buildEnrollments(courseId, students));
            course.setTypes(assignmentDAO.findTypesByCourse(courseId));
            course.setAssignments(assignmentDAO.findByCourse(courseId));
            GradingScale scale = gradingScaleDAO.findByCourse(courseId);
            course.setGradingScale(scale != null ? scale : new GradingScale());
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load the course: " + e.getMessage(), e);
        }
        return course;
    }

    private List<Enrollment> buildEnrollments(int courseId, List<Student> students) {
        Map<String, String> notes = studentDAO.getRosterNotes(courseId);

        Map<String, Map<Integer, Double>> scoresByStudent = new HashMap<>();
        for (ScoreEntry entry : scoreDAO.getScores(courseId)) {
            if (entry.points() == null) {
                continue;
            }
            scoresByStudent
                    .computeIfAbsent(entry.studentId(), ignored -> new HashMap<>())
                    .put(entry.assignmentId(), entry.points());
        }

        List<Enrollment> enrollments = new ArrayList<>();
        for (Student student : students) {
            enrollments.add(new Enrollment(
                    student,
                    notes.get(student.getStudentId()),
                    scoresByStudent.getOrDefault(student.getStudentId(), Map.of())
            ));
        }
        return enrollments;
    }

    @Override
    public List<Course> getAllCourses(String semester, int year) {
        if (semester == null || semester.isBlank()) {
            throw new IllegalArgumentException("Semester is required.");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Invalid year.");
        }

        try {
            return courseDAO.getCourses(semester.trim(), year);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load courses: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Course> getAllCourses() {
        try {
            return courseDAO.getCourses();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load courses: " + e.getMessage(), e);
        }
    }
}
