package services;

import java.io.IOException;
import java.sql.SQLException;

public interface RosterManager {
    /** Imports a roster from a CSV file. */
    ImportResult importRoster(int courseId, String csvPath) throws IOException;

    /** Saves a note for a student in a course. */
    void saveStudentNote(int courseId, String studentId, String note);

    /** Previews roster changes without saving them. */
    RosterPreview previewRoster(int courseId, String csvPath) throws IOException, SQLException;

    /** Applies the roster changes from a preview. */
    ImportResult applyRosterPreview(int courseId, RosterPreview preview) throws SQLException;
}
