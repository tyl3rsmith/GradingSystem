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
//    final LoginManager[] loginManager = new LoginManager[1];
//    SwingUtilities.invokeLater(() -> {
//        try {
//            loginManager[0] = new LoginManagerImpl(new ProfessorDAOImpl());
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }
//
//        LoginFrame loginFrame = new LoginFrame(loginManager[0], professor -> new DashboardFrame(professor).setVisible(true)
//        );
//
//        loginFrame.setVisible(true);
//    });

    ProfessorDAO professorDAO = null;
    try {
        professorDAO = new ProfessorDAOImpl();
    } catch (SQLException e) {
        System.out.println("\n[FAILED] " + e.getMessage());
        if (e.getCause() != null) {
            System.out.println("Cause: " + e.getCause());
        }
        System.exit(1);
    }

    CourseDAO courseDAO = new CourseDAOImpl();

    Professor professor = null;
    try {
        professor = professorDAO.findByUsername("username");
        System.out.println(professor.getId());
        System.out.println(professor.getName());
    } catch (SQLException e) {
        System.out.println("\n[FAILED] " + e.getMessage());
        if (e.getCause() != null) {
            System.out.println("Cause: " + e.getCause());
        }
        System.exit(1);
    }

    int courseID = -1;
    try {
        courseID = courseDAO.createCourse(professor, "Demo Course", "Fall", 2026, 10, "ASSIGNMENT");
    } catch (SQLException e) {
        throw new RuntimeException(e);
    }
    System.out.println(courseID);




}