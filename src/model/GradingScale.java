package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Maps a percentage (0-100 which may exceed 100 with bonus points) to a letter grade.
 * Boundaries are sorted from highest to lowest minimum.
 */

public class GradingScale {
    private final List<GradeBoundary> boundaries;

    /** Default constructor with the default scale, the professor can customize this. */
    public GradingScale() {
        this(List.of(
                new GradeBoundary("A", 93),
                new GradeBoundary("A-", 90),
                new GradeBoundary("B+", 87),
                new GradeBoundary("B", 83),
                new GradeBoundary("B-", 80),
                new GradeBoundary("C+", 77),
                new GradeBoundary("C", 73),
                new GradeBoundary("C-", 70),
                new GradeBoundary("D+", 67),
                new GradeBoundary("D", 63), // no D- since BU doesn't have these
                new GradeBoundary("F", 0)));
    }

    public GradingScale(List<GradeBoundary> boundaries) {
        validate(boundaries);
        List<GradeBoundary> sorted = new ArrayList<>(boundaries);
        sorted.sort(Comparator.comparingDouble(GradeBoundary::minPercent).reversed()); // sort by highest to lowest minimum
        this.boundaries = List.copyOf(sorted);
    }

    private static void validate(List<GradeBoundary> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("A grading scale needs at least one letter.");
        }

        Set<String> letters = new HashSet<>(); // track duplicate letters
        Set<Double> minimums = new HashSet<>(); // track duplicate minimums

        boolean hasZero = false;

        for (GradeBoundary b : list) {
            if (b.letter() == null || b.letter().isBlank()) {
                throw new IllegalArgumentException("Every grade needs a letter.");
            }

            if (b.minPercent() < 0) {
                throw new IllegalArgumentException("Minimum percent can't be negative.");
            }

            if (!letters.add(b.letter())) {
                throw new IllegalArgumentException("Duplicate letter: " + b.letter());
            }

            if (!minimums.add(b.minPercent())) {
                throw new IllegalArgumentException("Two letters share the minimum " + b.minPercent());
            }

            if (b.minPercent() == 0) hasZero = true;
        }
        if (!hasZero) {
            throw new IllegalArgumentException("The lowest grade must start at 0 so every score gets a letter.");
        }
    }

    public List<GradeBoundary> getBoundaries() { return boundaries; }

    /** First boundary (highest to lowest) whose minimum the percent is in range of. */
    public String letterFor(double percent) {
        for (GradeBoundary b : boundaries) {
            if (percent >= b.minPercent()) return b.letter();
        }
        return boundaries.get(boundaries.size() - 1).letter();   // fall through for negative percentages assigns a grade of F
    }
}