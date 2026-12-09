import database.CourseDAO;
import database.ProfessorDAO;
import database.impl.CourseDAOImpl;
import database.impl.ProfessorDAOImpl;
import model.Course;
import model.Professor;
import services.LoginManager;
import services.impl.LoginManagerImpl;
import ui.DashboardFrame;
import ui.LoginFrame;

import javax.swing.SwingUtilities;
import java.sql.SQLException;

void main() {
    final LoginManager[] loginManager = new LoginManager[1];
    SwingUtilities.invokeLater(() -> {
        try {
            loginManager[0] = new LoginManagerImpl(new ProfessorDAOImpl());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        LoginFrame loginFrame = new LoginFrame(loginManager[0], professor -> new DashboardFrame(professor).setVisible(true)
        );

        loginFrame.setVisible(true);
    });

//    SQL Statements for visualization and debug
//    SELECT * FROM professor;

//    SELECT * FROM course ORDER BY year, semester, name;

//    SELECT * FROM student ORDER BY student_id;

//    SELECT * FROM enrollment ORDER BY course_id, student_id;

//    SELECT * FROM assignment_type ORDER BY course_id, name;

//    SELECT * FROM assignment ORDER BY course_id, parent_id, id;

//    SELECT * FROM score ORDER BY course_id, student_id, assignment_id;

//    SELECT * FROM grading_scale ORDER BY course_id, min_percent DESC;

//    This counts the number of rows in each table
//    SELECT 'professor' AS tbl, COUNT(*) AS rows FROM professor
//    UNION ALL SELECT 'course',          COUNT(*) FROM course
//    UNION ALL SELECT 'student',         COUNT(*) FROM student
//    UNION ALL SELECT 'enrollment',      COUNT(*) FROM enrollment
//    UNION ALL SELECT 'assignment_type', COUNT(*) FROM assignment_type
//    UNION ALL SELECT 'assignment',      COUNT(*) FROM assignment
//    UNION ALL SELECT 'score',           COUNT(*) FROM score
//    UNION ALL SELECT 'grading_scale',   COUNT(*) FROM grading_scale;

//    Rosters per course
//    SELECT c.name AS course, c.semester, c.year,
//            s.student_id, s.name, s.email, e.active, e.notes
//    FROM enrollment e
//    JOIN course c  ON c.id = e.course_id
//    JOIN student s ON s.student_id = e.student_id
//    ORDER BY c.id, s.name;
}