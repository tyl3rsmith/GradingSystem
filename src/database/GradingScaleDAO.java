package database;

import model.GradingScale;
import java.sql.SQLException;

public interface GradingScaleDAO {
    /** Returns the course's grading scale, or null if none has been saved. */
    GradingScale findByCourse(int courseId) throws SQLException;

    /** Replaces the course's current grading scale. */
    void saveForCourse(int courseId, GradingScale scale) throws SQLException;

    /** Reuses one course's grading scale in another course */
    void copy(int fromCourseId, int toCourseId) throws SQLException;
}