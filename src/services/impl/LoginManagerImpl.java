package services.impl;

import database.ProfessorDAO;
import model.Professor;
import services.LoginManager;

import java.sql.SQLException;
import java.util.Objects;

/**
 * Handles professor login by validating credentials and retrieving
 * the professor's account through ProfessorDAO.
 */

public class LoginManagerImpl implements LoginManager {
    private final ProfessorDAO professorDAO;

    public LoginManagerImpl(ProfessorDAO professorDAO) {
        this.professorDAO = Objects.requireNonNull(professorDAO);
    }

    @Override
    public Professor login(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Username and password are required."
            );
        }

        Professor professor;
        try {
            professor = professorDAO.findByUsername(username.trim());
        } catch (SQLException e) {
            throw new IllegalStateException("Login is unavailable: " + e.getMessage(), e);
        }

        if (professor == null
                || !Objects.equals(professor.getPassword(), password)) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        return professor;
    }
}