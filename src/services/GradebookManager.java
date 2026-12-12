package services;

import model.StudentGrade;

import java.util.List;

public interface GradebookManager {
    List<StudentGrade> getGradebook(int courseId);
}
