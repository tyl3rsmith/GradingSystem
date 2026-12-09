package model;

/** One row of a grading scale, a letter and the lowest percent that earns it. */
public record GradeBoundary(String letter, double minPercent) {}