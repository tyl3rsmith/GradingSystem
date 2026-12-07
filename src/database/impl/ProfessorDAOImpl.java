package database.impl;

import database.ProfessorDAO;
import model.Professor;

public class ProfessorDAOImpl implements ProfessorDAO {
    @Override
    public Professor findByUsername(String username) {
        if ("username".equals(username)) {
            return new Professor(
                    1, "Demo", "Professor", "username", "password"
                    //Dummy data for testing login - change later.
            );
        }

        return null;
    }
}