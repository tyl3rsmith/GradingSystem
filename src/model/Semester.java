package model;

/**
 * Represents a semester by its academic term and year.
 */

public class Semester {
    private final String term;
    private final int year;

    public Semester(String term, int year) {
        this.term = term;
        this.year = year;
    }

    public String getTerm() {
        return term;
    }

    public int getYear() {
        return year;
    }

    @Override
    public String toString() {
        return term + " " + year;
    }
}