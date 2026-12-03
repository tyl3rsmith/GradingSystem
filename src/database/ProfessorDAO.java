package database;

import model.Professor;

public interface ProfessorDAO {
    Professor findByUsername(String username);
}
