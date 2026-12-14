package database;

import java.util.List;

public interface ScoreDAO {

    record ScoreEntry(String studentId, int assignmentId, Double points) {
    }

    void saveScore(int courseId, String studentId, int assignmentId, Double points);

    List<ScoreEntry> getScores(int courseId);

}
