package database;

import java.util.List;

public interface ScoreDAO {

    record AssignmentInfo(int id, String name, String typeName, Double maxPoints) {
    }

    record ScoreEntry(String studentId, int assignmentId, Double points) {
    }

    AssignmentInfo findAssignment(int courseId, String assignmentName);

    void saveScore(int courseId, String studentId, int assignmentId, Double points);

    List<ScoreEntry> getScores(int courseId);

    int countScores(int courseId);
}
