package services.impl;

import csv.CSVReader;
import csv.CSVValidator;
import database.ScoreDAO;
import database.ScoreDAO.AssignmentInfo;
import database.StudentDAO;
import services.GradeManager;
import services.ImportResult;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GradeManagerImpl implements GradeManager {

    private final ScoreDAO scoreDAO;
    private final StudentDAO studentDAO;
    private final CSVReader reader = new CSVReader();
    private final CSVValidator validator = new CSVValidator();

    public GradeManagerImpl(ScoreDAO scoreDAO, StudentDAO studentDAO) {
        this.scoreDAO = scoreDAO;
        this.studentDAO = studentDAO;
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

            AssignmentInfo assignment = scoreDAO.findAssignment(courseId, assignmentName);
            if (assignment == null) {
                result.addError(line, "Assignment \"" + assignmentName + "\" does not exist in this course.");
                continue;
            }
            if (!typeName.isEmpty() && !typeName.equalsIgnoreCase(assignment.typeName())) {
                result.addError(line, "\"" + assignment.name() + "\" is a " + assignment.typeName()
                        + " assignment, but the file says " + typeName + ".");
                continue;
            }
            if (!studentDAO.isEnrolled(courseId, id)) {
                result.addError(line, "Student " + id + " is not on the class roster.");
                continue;
            }
            if (!seen.add(id + "|" + assignment.id())) {
                result.addError(line, "Duplicate score for student " + id + " on \"" + assignment.name() + "\".");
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
                Double max = assignment.maxPoints();
                if (max != null && points > max) {
                    result.addWarning(line, "Score " + scoreText + " is above the max of " + formatPoints(max)
                            + " for \"" + assignment.name() + "\" (counted as bonus).");
                }
            }

            scoreDAO.saveScore(courseId, id, assignment.id(), points);
            result.addSaved();
        }
        return result;
    }

    private static String formatPoints(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

}
