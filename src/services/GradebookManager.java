package services;

import model.Course;
import model.StudentGrade;

import java.util.List;

public interface GradebookManager {
    List<StudentGrade> getGradebook(Course course);
}
