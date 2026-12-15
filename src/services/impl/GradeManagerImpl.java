package services.impl;

import csv.CSVReader;
import csv.CSVValidator;
import database.ScoreDAO;
import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.ContinualAssignment;
import model.CompositeAssignment.DiscreteAssignment;
import model.Course;
import model.Enrollment;
import services.CourseManager;
import services.GradeManager;
import services.ImportResult;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GradeManagerImpl implements GradeManager {

    private final ScoreDAO scoreDAO;
    private final CourseManager courseManager;
    private final CSVReader reader = new CSVReader();
    private final CSVValidator validator = new CSVValidator();

    /**
     * Handles score imports from CSV files by validating student IDs,
     * assignments, and scores before saving them to the database.
     */

    public GradeManagerImpl(ScoreDAO scoreDAO, CourseManager courseManager) {
        this.scoreDAO = scoreDAO;
        this.courseManager = courseManager;
    }

    @Override
    public ImportResult importScores(int courseId, String csvPath) throws IOException {
        ImportResult result = new ImportResult();
        List<String[]> rows = reader.readCSV(csvPath);

        if (rows.isEmpty()) {
            result.addError(1, "File is empty.");
            return result;
        }

        Map<String, Integer> header = validator.indexHeader(rows.get(0));
        List<String> missing = validator.missingColumns(header, "student_id", "assignment_name", "score");
        if (!missing.isEmpty()) {
            result.addError(1, "Missing required column(s): " + String.join(", ", missing));
            return result;
        }

        Course course = courseManager.openCourse(courseId);
        Map<String, Assignment> assignmentsByName = new HashMap<>();
        collectAssignments(course.getAssignments(), assignmentsByName);

        Set<String> enrolledIds = new HashSet<>();
        for (Enrollment enrollment : course.getEnrollments()) {
            if (enrollment.isActive()) {
                enrolledIds.add(enrollment.getStudent().getStudentId());
            }
        }

        List<PendingScore> pendingScores = new java.util.ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 1; i < rows.size(); i++) {
            int line = i + 1;
            String[] row = rows.get(i);
            if (validator.isBlankRow(row)) {
                continue;
            }

            String id = validator.value(row, header, "student_id");
            String assignmentName = validator.value(row, header, "assignment_name");
            String typeName = validator.value(row, header, "assignment_type");
            String scoreText = validator.value(row, header, "score");

            if (id.isEmpty()) {
                result.addError(line, "Student ID is missing.");
                continue;
            }
            if (assignmentName.isEmpty()) {
                result.addError(line, "Assignment name is missing.");
                continue;
            }

            Assignment assignment = assignmentsByName.get(assignmentName.toLowerCase());
            if (assignment == null) {
                result.addError(line, "Assignment \"" + assignmentName + "\" does not exist in this course.");
                continue;
            }
            if (!typeName.isEmpty() && !typeName.equalsIgnoreCase(assignment.getType().getName())) {
                result.addError(line, "\"" + assignment.getName() + "\" is a " + assignment.getType().getName()
                        + " assignment, but the file says " + typeName + ".");
                continue;
            }
            if (!enrolledIds.contains(id)) {
                result.addError(line, "Student " + id + " is not on the class roster.");
                continue;
            }
            if (!seen.add(id + "|" + assignment.getId())) {
                result.addError(line, "Duplicate score for student " + id + " on \"" + assignment.getName() + "\".");
                continue;
            }

            Double points = null;
            if (!scoreText.isEmpty()) {
                try {
                    points = Double.parseDouble(scoreText);
                } catch (NumberFormatException e) {
                    result.addError(line, "Score \"" + scoreText + "\" is not a number.");
                    continue;
                }
                if (points < 0) {
                    result.addError(line, "Score " + scoreText + " is negative.");
                    continue;
                }
                if (assignment instanceof DiscreteAssignment discrete && points > discrete.getMaxPoints()) {
                    result.addWarning(line, "Score " + scoreText + " is above the max of " + formatPoints(discrete.getMaxPoints())
                            + " for \"" + assignment.getName() + "\" (counted as bonus).");
                }
            }

            pendingScores.add(new PendingScore(id, assignment.getId(), points));
        }

        // Do not save anything if validation found errors.
        if (result.hasErrors()) {
            return result;
        }

        // Save all validated scores.
        for (PendingScore pending : pendingScores) {
            scoreDAO.saveScore(courseId, pending.studentId(), pending.assignmentId(), pending.points());
            result.addSaved();
        }

        return result;
    }

    private static void collectAssignments(List<Assignment> assignments, Map<String, Assignment> byName) {
        for (Assignment assignment : assignments) {
            byName.put(assignment.getName().toLowerCase(), assignment);
            if (assignment instanceof ContinualAssignment group) {
                collectAssignments(group.getChildren(), byName);
            }
        }
    }

    private static String formatPoints(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private record PendingScore(String studentId, int assignmentId, Double points) {}

}
