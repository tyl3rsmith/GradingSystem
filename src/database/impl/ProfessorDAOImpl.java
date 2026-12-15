package database.impl;

import database.DatabaseConnection;
import database.ProfessorDAO;
import model.Professor;

import java.sql.*;

/**
 * Implements ProfessorDAO to retrieve professor account information
 * from the database using a professor's username.
 */

public class ProfessorDAOImpl implements ProfessorDAO {

    @Override
    public Professor findByUsername(String username) throws SQLException {
        String sql = "SELECT id, first_name, last_name, username, password FROM professor WHERE username = ?";

        Connection db = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = db.prepareStatement(sql)) {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Professor(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("username"),
                        rs.getString("password"));
            }
        }
    }
}