public class LoginManager {
    public Professor login(String username, String password) {
        // todo
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password must be provided.");
        }
        // verify credentials in the database
        // return the professor objects
        return null;
    }

}
