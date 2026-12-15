package services;

import java.io.IOException;

public interface GradeManager {
    /** Imports student scores from a CSV file. */
    ImportResult importScores(int courseId, String csvPath) throws IOException;
}
