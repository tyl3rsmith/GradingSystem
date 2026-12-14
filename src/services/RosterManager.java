package services;

import java.io.IOException;
import java.sql.SQLException;

public interface RosterManager {
    ImportResult importRoster(int courseId, String csvPath) throws IOException;
    void saveStudentNote(int courseId, String studentId, String note);
    RosterPreview previewRoster(int courseId, String csvPath) throws IOException, SQLException;
    ImportResult applyRosterPreview(int courseId, RosterPreview preview) throws SQLException;
}
