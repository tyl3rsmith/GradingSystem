package services;

import model.Professor;

public interface LoginManager {
    /** Authenticates a professor and returns their account if successful. */
    Professor login(String username, String password);
}
