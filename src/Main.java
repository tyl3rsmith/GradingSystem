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

/** Main Entry Point:
 * creates the DAOs and managers, connects them, and opens the login window */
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
                new CourseManagerImpl(courseDAO, studentDAO, assignmentDAO, gradingScaleDAO, scoreDAO);
        AssignmentManager assignmentManager =
                new AssignmentManagerImpl(assignmentDAO, courseDAO);
        RosterManager rosterManager =
                new RosterManagerImpl(studentDAO);
        GradeManager gradeManager =
                new GradeManagerImpl(scoreDAO, courseManager);
        GradebookManager gradebookManager =
                new GradebookManagerImpl();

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
