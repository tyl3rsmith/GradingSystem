import database.impl.ProfessorDAOImpl;
import services.LoginManager;
import services.impl.LoginManagerImpl;
import ui.DashboardFrame;
import ui.LoginFrame;

import javax.swing.SwingUtilities;

void main() {
    SwingUtilities.invokeLater(() -> {
        LoginManager loginManager = new LoginManagerImpl(new ProfessorDAOImpl());

        LoginFrame loginFrame = new LoginFrame(loginManager, professor -> new DashboardFrame(professor).setVisible(true)
        );

        loginFrame.setVisible(true);
    });
}