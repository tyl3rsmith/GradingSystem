package database;

import model.Student;

import java.util.List;

public interface StudentDAO {
    void saveStudent(Student student);
    void enroll(int courseId, String studentId);
    boolean isEnrolled(int courseId, String studentId);
    List<Student> getRoster(int courseId);
}
