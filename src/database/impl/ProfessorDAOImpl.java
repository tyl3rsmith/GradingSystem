package database.impl;

import database.DatabaseConnection;
import database.ProfessorDAO;
import model.Professor;

import java.sql.*;

public class ProfessorDAOImpl implements ProfessorDAO {
    private Connection db = DatabaseConnection.getConnection();

    public ProfessorDAOImpl() throws SQLException {
    }

    @Override
    public Professor findByUsername(String user) throws SQLException {
        // attributes
        int id = -1;
        String firstName = "";
        String lastName = "";
        String username = "";
        String password = "";

        // query database for professor
        try (PreparedStatement pstmt = db.prepareStatement("SELECT * FROM professor WHERE username = ?")) {
            pstmt.setString(1, user);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    id = rs.getInt(1);
                    firstName = rs.getString(2);
                    lastName = rs.getString(3);
                    username = rs.getString(4);
                    password = rs.getString(5);
                }
            }

        } catch (SQLException e) {
            System.out.println("\n[FAILED] " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Cause: " + e.getCause());
            }
            System.exit(1);
        } finally {
            DatabaseConnection.close();
        }

        // edit this to allow another login attempt
        if (id == -1 || firstName.isBlank() || lastName.isBlank() || username.isBlank() || password.isBlank()) {
            throw new SQLException("Professor doesn't exist in the database");
    }

        return new Professor(id, firstName, lastName, username, password);
    }
}