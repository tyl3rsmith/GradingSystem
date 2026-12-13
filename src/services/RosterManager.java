package services;

import model.Student;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface RosterManager {
    ImportResult importRoster(int courseId, String csvPath) throws IOException;
    List<Student> getRoster(int courseId);
    Map<String, String> getRosterNotes(int courseId);
    void saveStudentNote(int courseId, String studentId, String note);
}
