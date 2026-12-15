package services;

import model.Course;
import model.StudentGrade;

import java.util.List;

public interface GradebookManager {
    /** Returns the calculated gradebook entries for a course. */
    List<StudentGrade> getGradebook(Course course);
}
