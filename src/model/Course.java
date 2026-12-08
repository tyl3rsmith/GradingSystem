package model;

public class Course {
    private int id;
    private String name;
    private String semester;
    private int year;
    private int assignmentCount;
    private String weightingMode;

    public Course(int id, String name, String semester, int year, int assignmentCount, String weightingMode) {
        this.id = id;
        this.name = name;
        this.semester = semester;
        this.year = year;
        this.assignmentCount = assignmentCount;
        this.weightingMode = weightingMode;
    }

    public String getName() {
        return name;
    }

    public int getAssignmentCount() {
        return assignmentCount;
    }

    public int getId() {
        return id;
    }

    public int getYear() {
        return year;
    }

    public String getSemester() {
        return semester;
    }

    public String getWeightingMode() {
        return weightingMode;
    }
}