package services.impl;

import database.ProfessorDAO;
import model.Professor;
import services.LoginManager;

import java.sql.SQLException;
import java.util.Objects;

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

        Professor professor = null;
        try {
            professor = professorDAO.findByUsername(username.trim());
        } catch (SQLException e) {
            e.printStackTrace();
            System.exit(1);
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