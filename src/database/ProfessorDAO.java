package database;

import model.Professor;

import java.sql.SQLException;

public interface ProfessorDAO {
    Professor findByUsername(String username) throws SQLException;
}
