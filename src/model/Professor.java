package model;

public class Professor {

    private int id;
    private String firstName;
    private String lastName;
    private String username;
    private String password;

    public Professor(int id, String firstName, String lastName, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public int getId() {
        return id;
    }

    public String getName() {

        return firstName + " " + lastName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}