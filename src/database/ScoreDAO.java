package database;

import java.util.List;

public interface ScoreDAO {

    /** Stores a student's score for a specific assignment. */
    record ScoreEntry(String studentId, int assignmentId, Double points) { }

    /** Stores a student's score for an assignment. */
    void saveScore(int courseId, String studentId, int assignmentId, Double points);

    /** Returns all assignment scores for a course. */
    List<ScoreEntry> getScores(int courseId);

}
