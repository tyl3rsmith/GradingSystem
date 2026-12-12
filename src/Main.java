import database.impl.AssignmentDAOImpl;
import database.impl.CourseDAOImpl;
import database.impl.GradingScaleDAOImpl;
import database.impl.ProfessorDAOImpl;
import database.impl.ScoreDAOImpl;
import database.impl.StudentDAOImpl;
import services.AssignmentManager;
import services.CourseManager;
import services.GradebookManager;
import services.GradeManager;
import services.LoginManager;
import services.RosterManager;
import services.impl.AssignmentManagerImpl;
import services.impl.CourseManagerImpl;
import services.impl.GradebookManagerImpl;
import services.impl.GradeManagerImpl;
import services.impl.LoginManagerImpl;
import services.impl.RosterManagerImpl;
import ui.DashboardFrame;
import ui.LoginFrame;

import javax.swing.SwingUtilities;

void main() {
    SwingUtilities.invokeLater(() -> {
        LoginManager loginManager =
                new LoginManagerImpl(new ProfessorDAOImpl());

        CourseDAOImpl courseDAO = new CourseDAOImpl();
        AssignmentDAOImpl assignmentDAO = new AssignmentDAOImpl();
        ScoreDAOImpl scoreDAO = new ScoreDAOImpl();
        StudentDAOImpl studentDAO = new StudentDAOImpl();
        GradingScaleDAOImpl gradingScaleDAO = new GradingScaleDAOImpl();

        CourseManager courseManager =
                new CourseManagerImpl(courseDAO);
        AssignmentManager assignmentManager =
                new AssignmentManagerImpl(assignmentDAO, courseDAO);
        RosterManager rosterManager =
                new RosterManagerImpl(studentDAO);
        GradeManager gradeManager =
                new GradeManagerImpl(scoreDAO, studentDAO);
        GradebookManager gradebookManager =
                new GradebookManagerImpl(
                        courseDAO,
                        studentDAO,
                        assignmentDAO,
                        scoreDAO,
                        gradingScaleDAO
                );

        LoginFrame loginFrame = new LoginFrame(
                loginManager,
                professor -> new DashboardFrame(
                        professor,
                        courseManager,
                        loginManager,
                        rosterManager,
                        gradeManager,
                        assignmentManager,
                        gradebookManager
                ).setVisible(true)
        );

        loginFrame.setVisible(true);
    });
}

// SQL statements for visualization and debugging:
// SELECT * FROM professor;
// SELECT * FROM course ORDER BY year, semester, name;
// SELECT * FROM student ORDER BY student_id;
// SELECT * FROM enrollment ORDER BY course_id, student_id;
// SELECT * FROM assignment_type ORDER BY course_id, name;
// SELECT * FROM assignment ORDER BY course_id, parent_id, id;
// SELECT * FROM score ORDER BY course_id, student_id, assignment_id;
// SELECT * FROM grading_scale ORDER BY course_id, min_percent DESC;
