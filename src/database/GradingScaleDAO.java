package database;

import model.GradingScale;
import java.sql.SQLException;

public interface GradingScaleDAO {
    /** Returns the grading scale configured for a course. */
    GradingScale findByCourse(int courseId) throws SQLException;
}