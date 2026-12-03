package model;

public class Course {

    private int id;
    private String courseName;
    private String semester;
    private int year;

    public Course(String courseName, String semester, int year) {
        this.courseName = courseName;
        this.semester = semester;
        this.year = year;
    }
}