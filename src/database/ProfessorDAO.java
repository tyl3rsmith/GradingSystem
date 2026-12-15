package database;

import model.Professor;

import java.sql.SQLException;

public interface ProfessorDAO {
    /** Finds a professor by their username. */
    Professor findByUsername(String username) throws SQLException;
}
