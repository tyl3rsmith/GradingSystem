package database;

import model.GradingScale;
import java.sql.SQLException;

public interface GradingScaleDAO {
    GradingScale findByCourse(int courseId) throws SQLException;
}