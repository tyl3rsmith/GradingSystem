package database;

import model.Enrollment;
import model.Student;

import java.util.List;
import java.util.Map;

public interface StudentDAO {
    /** Saves a student to the database. */
    void saveStudent(Student student);

    /** Enrolls a student in a course. */
    void enroll(int courseId, String studentId);

    /** Returns the active student roster for a course. */
    List<Student> getRoster(int courseId);

    /** Returns the notes associated with each student in a course. */
    Map<String, String> getRosterNotes(int courseId);

    /** Updates a student's roster note. */
    void updateRosterNote(int courseId, String studentId, String note);

    /** Returns all enrollments for a course, including inactive enrollments. */
    List<Enrollment> getAllEnrollments(int courseId);

    /** Deactivates a student's enrollment in a course. */
    void deactivateEnrollment(int courseId, String studentId);
}
