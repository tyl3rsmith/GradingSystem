package services;

import java.io.IOException;

public interface RosterManager {
    ImportResult importRoster(int courseId, String csvPath) throws IOException;
    void saveStudentNote(int courseId, String studentId, String note);
}
