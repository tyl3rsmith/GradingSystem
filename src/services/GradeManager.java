package services;

import java.io.IOException;

public interface GradeManager {
    ImportResult importScores(int courseId, String csvPath) throws IOException;
}
