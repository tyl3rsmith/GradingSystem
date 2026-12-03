package services;

import model.Professor;

public interface LoginManager {
    public Professor login(String username, String password);
}
