package model;

import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.AssignmentType;
import model.GradeStrategy.AssignmentWeightStrategy;
import model.GradeStrategy.GradeStrategy;
import model.GradeStrategy.TypeWeightStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Represents a course and stores its semester, enrollments, assignments,
 * assignment types, and grading scale. It also calculates student grades
 * using the grading strategy selected by the course's weighting mode.
 */

public class Course {
    private int id;
    private String name;
    private Semester semester;
    private int assignmentCount;
    private String weightingMode;
    private final GradeStrategy gradeStrategy;

    private List<Enrollment> enrollments = new ArrayList<>();
    private List<AssignmentType> types = new ArrayList<>();
    private List<Assignment> assignments = new ArrayList<>();
    private GradingScale gradingScale;

    public Course(int id, String name, String semester, int year, int assignmentCount, String weightingMode) {
        this.id = id;
        this.name = name;
        this.semester = new Semester(semester, year);
        this.assignmentCount = assignmentCount;
        this.weightingMode = weightingMode;
        this.gradeStrategy = "TYPE".equals(weightingMode)
                ? new TypeWeightStrategy()
                : new AssignmentWeightStrategy();
    }

    public Double calculateGrade(Map<Integer, Double> scores) {
        return gradeStrategy.calculate(assignments, scores);
    }

    public String getName() {
        return name;
    }

    public int getAssignmentCount() {
        return assignmentCount;
    }

    public int getId() {
        return id;
    }

    public int getYear() {
        return semester.getYear();
    }

    public String getSemester() {
        return semester.getTerm();
    }

    public Semester getSemesterInfo() {
        return semester;
    }
    public String getWeightingMode() {
        return weightingMode;
    }

    public List<Enrollment> getEnrollments() {
        return List.copyOf(enrollments);
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = new ArrayList<>(enrollments);
    }

    public List<AssignmentType> getTypes() {
        return List.copyOf(types);
    }

    public void setTypes(List<AssignmentType> types) {
        this.types = new ArrayList<>(types);
    }

    public List<Assignment> getAssignments() {
        return List.copyOf(assignments);
    }

    public void setAssignments(List<Assignment> assignments) {
        this.assignments = new ArrayList<>(assignments);
    }

    public GradingScale getGradingScale() {
        return gradingScale;
    }

    public void setGradingScale(GradingScale gradingScale) {
        this.gradingScale = gradingScale;
    }
}