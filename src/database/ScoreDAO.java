package database;

public interface ScoreDAO {

    record AssignmentInfo(int id, String name, String typeName, Double maxPoints) {
    }

    AssignmentInfo findAssignment(int courseId, String assignmentName);
    void saveScore(int courseId, String studentId, int assignmentId, Double points);
    int countScores(int courseId);
}
