package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a professor and stores their account information
 * and the courses they manage.
 */

public class Professor {

    private int id;
    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private List<Course> courses = new ArrayList<>();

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

    public List<Course> getCourses() {
        return List.copyOf(courses);
    }

    public void setCourses(List<Course> courses) {
        this.courses = new ArrayList<>(courses);
    }
}