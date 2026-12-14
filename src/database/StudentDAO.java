package database;

import model.Enrollment;
import model.Student;

import java.util.List;
import java.util.Map;

public interface StudentDAO {
    void saveStudent(Student student);
    void enroll(int courseId, String studentId);
    List<Student> getRoster(int courseId);
    Map<String, String> getRosterNotes(int courseId);
    void updateRosterNote(int courseId, String studentId, String note);
    List<Enrollment> getAllEnrollments(int courseId);
    void deactivateEnrollment(int courseId, String studentId);
}
