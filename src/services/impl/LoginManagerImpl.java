package services.impl;

import database.ProfessorDAO;
import model.Professor;

public class LoginManagerImpl implements services.LoginManager {

    private ProfessorDAO professorDAO;

    public LoginManagerImpl(ProfessorDAO professorDAO) {
        this.professorDAO = professorDAO;
    }

    public Professor login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password must be provided.");
        }

        Professor professor = professorDAO.findByUsername(username);

        if (professor == null) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        if (professor == null || !professor.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        return professor;
    }
}
