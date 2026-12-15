package model;

import java.util.Map;

/**
 * Represents a student's enrollment in a course, including their
 * notes, assignment scores, and active enrollment status.
 */

public class Enrollment {
    private final Student student;
    private final String notes;
    private final Map<Integer, Double> scores;
    private boolean active = true;

    public Enrollment(Student student, String notes, Map<Integer, Double> scores) {
        this.student = student;
        this.notes = notes == null ? "" : notes;
        this.scores = Map.copyOf(scores);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Student getStudent() {
        return student;
    }

    public String getNotes() {
        return notes;
    }

    public Map<Integer, Double> getScores() {
        return scores;
    }
}