public class Professor {
    private String firstName;
    private String lastName;
    private String username;
    private String password;

    public Professor(String firstName, String lastName, String username, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    public String getUsername() {
        return username;
    }
}